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
              <el-form-item label="应用">
                <el-select v-model="sourceAppId" placeholder="选择应用" style="width: 100%">
                  <el-option v-for="app in apps" :key="app.appId" :label="app.name" :value="app.appId" />
                </el-select>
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
              <el-form-item label="应用">
                <el-select v-model="targetAppId" placeholder="选择应用" style="width: 100%">
                  <el-option v-for="app in apps" :key="app.appId" :label="app.name" :value="app.appId" />
                </el-select>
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
        <el-progress :percentage="migrationStatus.progress" :status="progressStatus" />
        <div class="progress-info">
          <span>状态: {{ migrationStatus.status }}</span>
          <span>进度: {{ migrationStatus.completedTables }}/{{ migrationStatus.totalTables }} 表</span>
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
        @click="nextStep"
      >
        下一步
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useCredentialStore } from '@/stores/credential'
import { analyzeSource, getFieldMapping, executeMigration, type TableMapping, type MigrationStatus } from '@/api/migration'
import { ElMessage } from 'element-plus'

const credentialStore = useCredentialStore()
const credentials = computed(() => credentialStore.credentials)

const currentStep = ref(0)
const sourceCredentialId = ref('')
const sourceAppId = ref('')
const targetCredentialId = ref('')
const targetAppId = ref('')
const apps = ref<any[]>([])
const tableMappings = ref<TableMapping[]>([])
const migrationMode = ref('SAFE')
const migrateViews = ref(false)
const migrating = ref(false)
const migrationStatus = ref<MigrationStatus | null>(null)

const canProceed = computed(() => {
  if (currentStep.value === 0) return sourceAppId.value && targetAppId.value
  return true
})

const progressStatus = computed(() => {
  if (!migrationStatus.value) return undefined
  if (migrationStatus.value.status === 'COMPLETED') return 'success'
  if (migrationStatus.value.status === 'FAILED') return 'exception'
  return undefined
})

function getFieldTypeName(type: number): string {
  const typeMap: Record<number, string> = {
    1: '单行文本', 2: '多行文本', 3: '数字', 4: '货币', 5: '电话',
    6: '邮件', 7: '日期', 8: '时间', 9: '日期时间', 10: '单选',
    11: '多选', 12: '下拉框', 13: '级联选择', 14: '单选按钮', 15: '复选框',
    16: '地址', 17: '关联表', 18: '成员', 19: '附件', 20: '关联汇总',
    21: '公式', 22: '自增ID', 23: '创建人', 24: '创建时间', 25: '修改人',
    26: '修改时间', 27: '子表'
  }
  return typeMap[type] || `类型${type}`
}

async function nextStep() {
  if (currentStep.value === 0) {
    // 加载字段映射
    const res = await getFieldMapping({
      sourceAppId: sourceAppId.value,
      sourceCredentialId: sourceCredentialId.value,
      targetAppId: targetAppId.value,
      targetCredentialId: targetCredentialId.value
    })
    tableMappings.value = res.data
  }
  currentStep.value++
}

async function startMigration() {
  migrating.value = true
  try {
    const res = await executeMigration({
      sourceAppId: sourceAppId.value,
      sourceCredentialId: sourceCredentialId.value,
      targetAppId: targetAppId.value,
      targetCredentialId: targetCredentialId.value,
      mode: migrationMode.value,
      tableMappings: tableMappings.value.filter(t => t.selected),
      migrateViews: migrateViews.value
    })
    migrationStatus.value = res.data
    ElMessage.success('迁移任务已启动')
  } catch (e) {
    // 错误已被拦截器处理
  } finally {
    migrating.value = false
  }
}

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
.step-actions {
  margin-top: 24px;
  text-align: center;
}
</style>
