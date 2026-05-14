<template>
  <div class="credentials-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>凭证管理</h3>
          <el-button type="primary" @click="showDialog()">新增凭证</el-button>
        </div>
      </template>
      <el-table :data="credentials" v-loading="loading" border stripe>
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ row.type === 'mingdao_token' ? '明道云' : row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="实例 URL" min-width="250">
          <template #default="{ row }">
            {{ extractBaseUrl(row.properties) }}
          </template>
        </el-table-column>
        <el-table-column label="API Token" width="160">
          <template #default="{ row }">
            {{ maskToken(extractToken(row.properties)) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="showDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑凭证' : '新增凭证'" width="520px">
      <el-form :model="form" label-width="100px" label-position="top">
        <el-form-item label="连接名称">
          <el-input v-model="form.name" placeholder="例如：生产环境、测试环境" />
        </el-form-item>
        <el-form-item label="凭证类型">
          <el-select v-model="form.type" style="width: 100%">
            <el-option label="明道云 API Token" value="mingdao_token" />
          </el-select>
        </el-form-item>
        <el-form-item label="明道云实例 URL">
          <el-input v-model="form.baseUrl" placeholder="https://your-instance.mingdaoyun.cn" />
        </el-form-item>
        <el-form-item label="API Token">
          <el-input v-model="form.apiToken" type="password" placeholder="输入明道云 API Token" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useCredentialStore } from '@/stores/credential'
import { ElMessage } from 'element-plus'

const credentialStore = useCredentialStore()
const credentials = computed(() => credentialStore.credentials)
const loading = computed(() => credentialStore.loading)

const dialogVisible = ref(false)
const editingId = ref('')
const form = ref({ name: '', type: 'mingdao_token', baseUrl: '', apiToken: '' })

function extractBaseUrl(props?: string): string {
  if (!props) return '-'
  try {
    const obj = JSON.parse(props)
    return obj.base_url || '-'
  } catch { return '-' }
}

function extractToken(props?: string): string {
  if (!props) return ''
  try {
    const obj = JSON.parse(props)
    return obj.api_token || ''
  } catch { return '' }
}

function maskToken(token: string): string {
  if (!token) return '-'
  if (token.length <= 8) return '••••••••'
  return token.substring(0, 4) + '••••' + token.substring(token.length - 4)
}

function showDialog(row?: any) {
  if (row) {
    editingId.value = row.id
    form.value = {
      name: row.name,
      type: row.type,
      baseUrl: extractBaseUrl(row.properties),
      apiToken: extractToken(row.properties)
    }
  } else {
    editingId.value = ''
    form.value = { name: '', type: 'mingdao_token', baseUrl: '', apiToken: '' }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.name) {
    ElMessage.warning('请输入连接名称')
    return
  }
  if (!form.value.baseUrl) {
    ElMessage.warning('请输入实例 URL')
    return
  }
  if (!form.value.apiToken) {
    ElMessage.warning('请输入 API Token')
    return
  }

  // 组装 JSON 属性
  const properties = JSON.stringify({
    api_token: form.value.apiToken,
    base_url: form.value.baseUrl
  })

  const payload = {
    name: form.value.name,
    type: form.value.type,
    properties
  }

  if (editingId.value) {
    await credentialStore.update(editingId.value, payload)
  } else {
    await credentialStore.add(payload)
  }
  dialogVisible.value = false
  ElMessage.success('保存成功')
}

async function handleDelete(id: string) {
  await credentialStore.remove(id)
  ElMessage.success('删除成功')
}

onMounted(() => {
  credentialStore.loadCredentials()
})
</script>

<style scoped>
.credentials-page {
  max-width: 1200px;
  margin: 0 auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
