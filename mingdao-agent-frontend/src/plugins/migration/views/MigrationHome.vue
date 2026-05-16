<template>
  <div class="migration-home">
    <el-steps :active="currentStep" finish-status="success" align-center class="steps">
      <el-step title="选择源应用和表" />
      <el-step title="字段映射预览" />
      <el-step title="执行迁移" />
    </el-steps>

    <!-- 步骤1：选择源应用和目标 -->
    <div v-if="currentStep === 0" class="step-content">
      <el-row :gutter="24">
        <el-col :span="12">
          <el-card header="源应用（多选表）">
            <el-form label-width="100px">
              <el-form-item label="凭证">
                <el-select v-model="sourceCredentialId" placeholder="选择凭证" style="width: 100%">
                  <el-option
                    v-for="cred in credentials"
                    :key="cred.id"
                    :label="cred.name"
                    :value="cred.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="应用" v-if="sourceAppInfo">
                <el-tag type="success">{{ sourceAppInfo.name }}</el-tag>
              </el-form-item>
              <el-form-item label="工作表" v-if="worksheets.length > 0">
                <el-select v-model="selectedWorksheets" multiple placeholder="选择要迁移的工作表" style="width: 100%">
                  <el-option
                    v-for="ws in worksheets"
                    :key="ws.worksheetId"
                    :label="ws.name"
                    :value="ws.worksheetId"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="关联表" v-if="referencedWorksheets.length > 0">
                <div class="referenced-worksheets">
                  <div class="referenced-tip">
                    <el-alert title="以下工作表被选中的工作表引用，建议一起迁移" type="info" show-icon :closable="false" />
                  </div>
                  <el-checkbox-group v-model="selectedReferencedWorksheets">
                    <div v-for="ref in referencedWorksheets" :key="ref.worksheetId" class="referenced-item">
                      <el-checkbox :label="ref.worksheetId">
                        {{ ref.worksheetName }}
                      </el-checkbox>
                      <span class="referenced-reason">{{ ref.reason }}</span>
                    </div>
                  </el-checkbox-group>
                </div>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card header="目标应用">
            <el-form label-width="100px">
              <el-form-item label="凭证">
                <el-select v-model="targetCredentialId" placeholder="选择凭证" style="width: 100%">
                  <el-option
                    v-for="cred in credentials"
                    :key="cred.id"
                    :label="cred.name"
                    :value="cred.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="应用" v-if="targetAppInfo">
                <el-tag type="success">{{ targetAppInfo.name }}</el-tag>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 步骤2：字段映射预览 -->
    <div v-if="currentStep === 1" class="step-content">
      <el-card v-for="table in tableMappings" :key="table.sourceWorksheetId" class="mapping-card">
        <template #header>
          <div class="card-header">
            <el-checkbox v-model="table.selected">{{ table.sourceWorksheetName }}</el-checkbox>
            <el-tag v-if="table.hasConflicts" type="warning" size="small">存在冲突</el-tag>
          </div>
        </template>
        <el-table :data="table.fieldMappings" size="small" border>
          <el-table-column prop="sourceFieldName" label="源字段名" width="150" />
          <el-table-column prop="sourceFieldType" label="源类型" width="100">
            <template #default="{ row }">
              {{ getFieldTypeName(row.sourceFieldType) }}
            </template>
          </el-table-column>
          <el-table-column label="→" width="50" align="center" />
          <el-table-column label="目标字段名" width="200">
            <template #default="{ row }">
              <el-input v-model="row.targetFieldName" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="跳过" width="80" align="center">
            <template #default="{ row }">
              <el-checkbox v-model="row.skipped" />
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 步骤3：执行迁移 -->
    <div v-if="currentStep === 2" class="step-content">
      <el-card>
        <el-form label-width="120px">
          <el-form-item label="迁移模式">
            <el-radio-group v-model="migrationMode">
              <el-radio value="SAFE">安全模式（仅新增字段）</el-radio>
              <el-radio value="OVERWRITE">覆盖模式（删除重建）</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="迁移视图">
            <el-switch v-model="migrateViews" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="migrating" @click="startMigration">
              开始迁移
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 进度展示 -->
      <el-card v-if="migrationStatus" class="progress-card">
        <el-progress :percentage="migrationStatus.progress || 0" :status="progressStatus" />
        <div class="progress-info">
          <span>状态: {{ getStatusText(migrationStatus.status) }}</span>
          <span>进度: {{ migrationStatus.completedTables || 0 }}/{{ migrationStatus.totalTables || 0 }} 表</span>
        </div>
        <div v-if="migrationStatus.errorMessage" class="progress-error">
          <el-alert :title="migrationStatus.errorMessage" type="error" show-icon :closable="false" />
        </div>
      </el-card>
    </div>

    <!-- 导航按钮 -->
    <div class="step-actions">
      <el-button v-if="currentStep > 0" @click="currentStep--">上一步</el-button>
      <el-button
        v-if="currentStep < 2"
        type="primary"
        :disabled="!canProceed"
        :loading="loading"
        @click="nextStep"
      >
        下一步
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, onUnmounted } from 'vue'
import { useCredentialStore } from '@/stores/credential'
import { getAppInfo, getWorksheets, getFieldMapping, executeMigration, analyzeSource, getMigrationStatus, type TableMapping, type MigrationStatus, type ReferencedWorksheet, type MigrationPlan } from '@/api/migration'
import { ElMessage } from 'element-plus'

const credentialStore = useCredentialStore()
const credentials = computed(() => credentialStore.credentials)

const currentStep = ref(0)
const sourceCredentialId = ref('')
const sourceAppInfo = ref<{ appId: string; name: string } | null>(null)
const targetCredentialId = ref('')
const targetAppInfo = ref<{ appId: string; name: string } | null>(null)
const worksheets = ref<any[]>([])
const selectedWorksheets = ref<string[]>([])
const referencedWorksheets = ref<ReferencedWorksheet[]>([])
const selectedReferencedWorksheets = ref<string[]>([])
const tableMappings = ref<TableMapping[]>([])
const migrationMode = ref('SAFE')
const migrateViews = ref(false)
const migrating = ref(false)
const migrationStatus = ref<MigrationStatus | null>(null)
const eventSource = ref<EventSource | null>(null)
const analysisPlan = ref<MigrationPlan | null>(null)
const pollingTimer = ref<ReturnType<typeof setInterval> | null>(null)
const step0Analyzed = ref(false) // 标记步骤0是否已分析（用于显示关联表提示）

const canProceed = computed(() => {
  if (currentStep.value === 0) {
    return sourceCredentialId.value && targetCredentialId.value && sourceAppInfo.value && targetAppInfo.value
  }
  return true
})

const loading = ref(false)

const progressStatus = computed(() => {
  if (!migrationStatus.value) return undefined
  if (migrationStatus.value.status === 'COMPLETED') return 'success'
  if (migrationStatus.value.status === 'FAILED') return 'exception'
  return undefined
})

function getStatusText(status: string): string {
  const statusMap: Record<string, string> = {
    'INIT': '初始化',
    'ANALYZING': '分析中',
    'EXECUTING': '执行中',
    'COMPLETED': '已完成',
    'FAILED': '失败',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

// 监听凭证变化，加载应用信息和工作表列表
watch(sourceCredentialId, async (newVal) => {
  if (!newVal) {
    sourceAppInfo.value = null
    worksheets.value = []
    referencedWorksheets.value = []
    selectedReferencedWorksheets.value = []
    step0Analyzed.value = false
    return
  }
  try {
    const [appRes, wsRes] = await Promise.all([
      getAppInfo(newVal),
      getWorksheets(newVal)
    ])
    sourceAppInfo.value = appRes.data
    worksheets.value = wsRes.data || []
    step0Analyzed.value = false
  } catch (e) {
    sourceAppInfo.value = null
    worksheets.value = []
    referencedWorksheets.value = []
    selectedReferencedWorksheets.value = []
    step0Analyzed.value = false
    ElMessage.error('加载应用信息失败')
  }
})

// 监听目标凭证变化，加载目标应用信息
watch(targetCredentialId, async (newVal) => {
  if (!newVal) {
    targetAppInfo.value = null
    return
  }
  try {
    const res = await getAppInfo(newVal)
    targetAppInfo.value = res.data
  } catch (e) {
    targetAppInfo.value = null
    ElMessage.error('加载目标应用信息失败')
  }
})

function getFieldTypeName(type: number): string {
  const typeMap: Record<number, string> = {
    2: '文本', 3: '手机', 4: '座机', 5: '邮箱', 6: '数值',
    7: '证件', 8: '金额', 9: '单选', 10: '多选', 11: '下拉',
    14: '附件', 15: '日期', 16: '时间', 19: '地区', 21: '自由链接',
    22: '分段', 25: '大写金额', 26: '成员', 27: '部门', 28: '等级',
    29: '关联记录', 30: '他表字段', 31: '公式', 32: '文本拼接',
    33: '自动编号', 34: '子表', 35: '级联选择', 36: '检查框', 37: '汇总',
    38: '公式（日期）', 40: '定位', 41: '富文本', 46: '时间'
  }
  return typeMap[type] || `类型${type}`
}

async function nextStep() {
  if (currentStep.value === 0) {
    loading.value = true
    try {
      if (!step0Analyzed.value) {
        // 第一次点"下一步"：调用 analyze 接口获取迁移计划（包含跨表引用信息）
        const analyzeRes = await analyzeSource({
          sourceAppId: sourceAppInfo.value?.appId || '',
          sourceCredentialId: sourceCredentialId.value,
          targetAppId: targetAppInfo.value?.appId || '',
          targetCredentialId: targetCredentialId.value,
          selectedWorksheets: selectedWorksheets.value.length > 0 ? selectedWorksheets.value : undefined
        })
        analysisPlan.value = analyzeRes.data

        // 处理跨表引用提示
        if (analyzeRes.data.referencedWorksheets && analyzeRes.data.referencedWorksheets.length > 0) {
          referencedWorksheets.value = analyzeRes.data.referencedWorksheets
          selectedReferencedWorksheets.value = analyzeRes.data.referencedWorksheets.map(r => r.worksheetId)
          step0Analyzed.value = true
          // 不跳转，让用户看到关联表提示并确认
          loading.value = false
          return
        }
        // 没有关联表，直接进入下一步
        step0Analyzed.value = true
      }

      // 第二次点"下一步"或没有关联表：获取字段映射并跳转
      const allSelectedWorksheets = [
        ...selectedWorksheets.value,
        ...selectedReferencedWorksheets.value
      ]
      const selectedWs = allSelectedWorksheets.length > 0 ? allSelectedWorksheets : undefined

      const res = await getFieldMapping({
        sourceAppId: sourceAppInfo.value?.appId || '',
        sourceCredentialId: sourceCredentialId.value,
        targetAppId: targetAppInfo.value?.appId || '',
        targetCredentialId: targetCredentialId.value,
        selectedWorksheets: selectedWs
      })
      tableMappings.value = res.data
      currentStep.value++
    } catch (e) {
      // 错误已被拦截器处理
    } finally {
      loading.value = false
    }
  } else {
    currentStep.value++
  }
}

async function startMigration() {
  migrating.value = true
  try {
    const res = await executeMigration({
      sourceAppId: sourceAppInfo.value?.appId || '',
      sourceCredentialId: sourceCredentialId.value,
      targetAppId: targetAppInfo.value?.appId || '',
      targetCredentialId: targetCredentialId.value,
      mode: migrationMode.value,
      tableMappings: tableMappings.value.filter(t => t.selected),
      migrateViews: migrateViews.value
    })
    migrationStatus.value = res.data
    ElMessage.success('迁移任务已启动')
    // 订阅SSE进度推送
    subscribeProgress(res.data.taskId)
    // 同时启动轮询作为后备，防止SSE连接失败
    startPolling(res.data.taskId)
  } catch (e) {
    // 错误已被拦截器处理
  } finally {
    migrating.value = false
  }
}

function startPolling(taskId: number) {
  stopPolling()
  pollingTimer.value = setInterval(async () => {
    try {
      const res = await getMigrationStatus(taskId)
      if (res.data && migrationStatus.value) {
        migrationStatus.value.progress = res.data.progress
        migrationStatus.value.completedTables = res.data.completedTables
        migrationStatus.value.totalTables = res.data.totalTables
        migrationStatus.value.status = res.data.status
        if (res.data.errorMessage) {
          migrationStatus.value.errorMessage = res.data.errorMessage
        }
        // 任务结束时停止轮询
        if (res.data.status === 'COMPLETED' || res.data.status === 'FAILED' || res.data.status === 'CANCELLED') {
          stopPolling()
          closeSSE()
        }
      }
    } catch (e) {
      console.error('轮询迁移状态失败', e)
    }
  }, 3000) // 每3秒轮询一次
}

function stopPolling() {
  if (pollingTimer.value) {
    clearInterval(pollingTimer.value)
    pollingTimer.value = null
  }
}

function subscribeProgress(taskId: number) {
  // 关闭之前的连接
  closeSSE()
  // 创建新的SSE连接
  eventSource.value = new EventSource(`/api/v1/migration/progress/${taskId}`)
  // 监听progress事件
  eventSource.value.addEventListener('progress', (event) => {
    try {
      const data = JSON.parse(event.data)
      if (migrationStatus.value) {
        migrationStatus.value.progress = data.progress
        migrationStatus.value.completedTables = data.completedTables
        migrationStatus.value.totalTables = data.totalTables
        migrationStatus.value.status = data.progress >= 100 ? 'COMPLETED' : 'EXECUTING'
      }
    } catch (e) {
      console.error('解析进度数据失败', e)
    }
  })
  // 监听log事件
  eventSource.value.addEventListener('log', (event) => {
    try {
      const data = JSON.parse(event.data)
      console.log('迁移日志:', data.message)
    } catch (e) {
      console.error('解析日志数据失败', e)
    }
  })
  // 监听complete事件
  eventSource.value.addEventListener('complete', (event) => {
    try {
      const data = JSON.parse(event.data)
      if (migrationStatus.value) {
        migrationStatus.value.progress = 100
        migrationStatus.value.status = 'COMPLETED'
      }
      ElMessage.success('迁移完成')
      stopPolling()
      closeSSE()
    } catch (e) {
      console.error('解析完成数据失败', e)
    }
  })
  // 监听error事件
  eventSource.value.addEventListener('error', (event: Event) => {
    try {
      // SSE连接错误时event不是MessageEvent，没有data
      const msgEvent = event as MessageEvent
      if (msgEvent.data) {
        const data = JSON.parse(msgEvent.data)
        if (migrationStatus.value) {
          migrationStatus.value.status = 'FAILED'
          migrationStatus.value.errorMessage = data.message
        }
        ElMessage.error('迁移失败: ' + (data.message || '未知错误'))
        stopPolling()
        closeSSE()
      } else {
        // SSE连接断开
        console.error('SSE连接错误')
        closeSSE()
      }
    } catch (e) {
      console.error('SSE连接错误', e)
      closeSSE()
    }
  })
}

function closeSSE() {
  if (eventSource.value) {
    eventSource.value.close()
    eventSource.value = null
  }
}

onUnmounted(() => {
  closeSSE()
  stopPolling()
})

onMounted(() => {
  credentialStore.loadCredentials()
})
</script>

<style scoped>
.migration-home {
  max-width: 1200px;
  margin: 0 auto;
}
.steps {
  margin-bottom: 24px;
}
.step-content {
  min-height: 400px;
}
.mapping-card {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.progress-card {
  margin-top: 24px;
}
.progress-info {
  margin-top: 12px;
  display: flex;
  justify-content: space-between;
  color: #666;
}
.progress-error {
  margin-top: 12px;
}
.step-actions {
  margin-top: 24px;
  text-align: center;
}
.referenced-worksheets {
  width: 100%;
}
.referenced-tip {
  margin-bottom: 12px;
}
.referenced-item {
  display: flex;
  flex-direction: column;
  margin-bottom: 8px;
}
.referenced-reason {
  font-size: 12px;
  color: #909399;
  margin-left: 24px;
}
</style>
