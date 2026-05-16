<template>
  <div class="delete-worksheet">
    <el-card header="删除工作表">
      <el-form label-width="100px">
        <el-form-item label="选择凭证">
          <el-select v-model="credentialId" placeholder="选择凭证" style="width: 100%" @change="onCredentialChange">
            <el-option
              v-for="cred in credentials"
              :key="cred.id"
              :label="cred.name"
              :value="cred.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="应用" v-if="appInfo">
          <el-tag type="success">{{ appInfo.name }}</el-tag>
        </el-form-item>
        <el-form-item label="选择工作表" v-if="worksheets.length > 0">
          <el-select v-model="selectedWorksheets" multiple placeholder="选择要删除的工作表" style="width: 100%">
            <el-option
              v-for="ws in worksheets"
              :key="ws.worksheetId"
              :label="ws.name"
              :value="ws.worksheetId"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedWorksheets.length > 0">
          <el-alert
            :title="`即将删除 ${selectedWorksheets.length} 个工作表，此操作不可恢复！`"
            type="warning"
            show-icon
            :closable="false"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="danger"
            :loading="deleting"
            :disabled="selectedWorksheets.length === 0"
            @click="handleDelete"
          >
            删除选中的工作表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 删除结果 -->
    <el-card v-if="deleteResults.length > 0" class="result-card" header="删除结果">
      <el-table :data="deleteResults" size="small" border>
        <el-table-column prop="name" label="工作表名称" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.success ? 'success' : 'danger'" size="small">
              {{ row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="详情" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useCredentialStore } from '@/stores/credential'
import { getAppInfo, getWorksheets, deleteWorksheet } from '@/api/migration'
import { ElMessage, ElMessageBox } from 'element-plus'

const credentialStore = useCredentialStore()
const credentials = computed(() => credentialStore.credentials)

const credentialId = ref('')
const appInfo = ref<{ appId: string; name: string } | null>(null)
const worksheets = ref<Array<{ worksheetId: string; name: string }>>([])
const selectedWorksheets = ref<string[]>([])
const deleting = ref(false)
const deleteResults = ref<Array<{ name: string; success: boolean; message: string }>>([])

async function onCredentialChange() {
  if (!credentialId.value) {
    appInfo.value = null
    worksheets.value = []
    return
  }
  try {
    const [appRes, wsRes] = await Promise.all([
      getAppInfo(credentialId.value),
      getWorksheets(credentialId.value)
    ])
    appInfo.value = appRes.data
    worksheets.value = wsRes.data || []
    selectedWorksheets.value = []
    deleteResults.value = []
  } catch (e) {
    appInfo.value = null
    worksheets.value = []
    ElMessage.error('加载应用信息失败')
  }
}

async function handleDelete() {
  if (selectedWorksheets.value.length === 0) return

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedWorksheets.value.length} 个工作表吗？此操作不可恢复！`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return // 用户取消
  }

  deleting.value = true
  deleteResults.value = []

  for (const worksheetId of selectedWorksheets.value) {
    const worksheet = worksheets.value.find(ws => ws.worksheetId === worksheetId)
    const name = worksheet?.name || worksheetId

    try {
      await deleteWorksheet(worksheetId, credentialId.value)
      deleteResults.value.push({ name, success: true, message: '删除成功' })
    } catch (e: any) {
      deleteResults.value.push({
        name,
        success: false,
        message: e.message || '删除失败'
      })
    }
  }

  deleting.value = false

  const successCount = deleteResults.value.filter(r => r.success).length
  const failCount = deleteResults.value.filter(r => !r.success).length

  // 先显示消息，再刷新列表（刷新会清空 deleteResults）
  if (failCount === 0) {
    ElMessage.success(`成功删除 ${successCount} 个工作表`)
  } else {
    ElMessage.warning(`删除完成：${successCount} 个成功，${failCount} 个失败`)
  }

  // 刷新工作表列表
  await onCredentialChange()
}

onMounted(() => {
  credentialStore.loadCredentials()
})
</script>

<style scoped>
.delete-worksheet {
  max-width: 800px;
  margin: 0 auto;
}
.result-card {
  margin-top: 24px;
}
</style>
