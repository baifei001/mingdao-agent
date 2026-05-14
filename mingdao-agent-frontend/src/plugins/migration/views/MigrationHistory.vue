<template>
  <div class="migration-history">
    <el-card>
      <template #header>
        <h3>迁移历史</h3>
      </template>
      <el-table :data="history" v-loading="loading" border stripe>
        <el-table-column prop="taskId" label="任务ID" width="80" />
        <el-table-column prop="sourceAppName" label="源应用" width="150" />
        <el-table-column prop="targetAppName" label="目标应用" width="150" />
        <el-table-column prop="mode" label="模式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.mode === 'SAFE' ? 'success' : 'danger'" size="small">
              {{ row.mode === 'SAFE' ? '安全模式' : '覆盖模式' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="进度" width="120">
          <template #default="{ row }">
            {{ row.completedTables }}/{{ row.totalTables }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row.taskId)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="迁移详情" width="800px">
      <div v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务ID">{{ detail.taskId }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ detail.status }}</el-descriptions-item>
          <el-descriptions-item label="源应用">{{ detail.sourceAppName }}</el-descriptions-item>
          <el-descriptions-item label="目标应用">{{ detail.targetAppName }}</el-descriptions-item>
          <el-descriptions-item label="模式">{{ detail.mode }}</el-descriptions-item>
          <el-descriptions-item label="进度">{{ detail.completedTables }}/{{ detail.totalTables }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
        </el-descriptions>

        <h4 style="margin-top: 16px">迁移日志</h4>
        <el-table :data="logs" size="small" border max-height="300">
          <el-table-column prop="tableName" label="表名" width="150" />
          <el-table-column prop="level" label="级别" width="80">
            <template #default="{ row }">
              <el-tag :type="row.level === 'ERROR' ? 'danger' : row.level === 'WARN' ? 'warning' : 'info'" size="small">
                {{ row.level }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="message" label="消息" />
          <el-table-column prop="createdAt" label="时间" width="180" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMigrationHistory, getMigrationHistoryDetail, getMigrationLogs, type MigrationHistory } from '@/api/migration'

const history = ref<MigrationHistory[]>([])
const loading = ref(false)
const detailVisible = ref(false)
const detail = ref<MigrationHistory | null>(null)
const logs = ref<any[]>([])

function getStatusType(status: string): 'success' | 'danger' | 'warning' | 'info' | undefined {
  const map: Record<string, 'success' | 'danger' | 'warning' | 'info'> = {
    'COMPLETED': 'success',
    'FAILED': 'danger',
    'EXECUTING': 'warning',
    'INIT': 'info'
  }
  return map[status]
}

function getStatusText(status: string) {
  const map: Record<string, string> = {
    'INIT': '初始化',
    'ANALYZING': '分析中',
    'MAPPING': '映射中',
    'EXECUTING': '执行中',
    'COMPLETED': '已完成',
    'FAILED': '失败',
    'ROLLED_BACK': '已回滚',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

async function viewDetail(taskId: number) {
  const res = await getMigrationHistoryDetail(taskId)
  detail.value = res.data
  const logsRes = await getMigrationLogs(taskId)
  logs.value = logsRes.data
  detailVisible.value = true
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getMigrationHistory()
    history.value = res.data
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.migration-history {
  max-width: 1200px;
  margin: 0 auto;
}
</style>
