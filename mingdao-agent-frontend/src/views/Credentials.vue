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
            <el-tag size="small">{{ row.type === 'mingdao_hap' ? '明道云 HAP' : row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="实例 URL" min-width="250">
          <template #default="{ row }">
            {{ extractBaseUrl(row.properties) }}
          </template>
        </el-table-column>
        <el-table-column label="AppKey" width="160">
          <template #default="{ row }">
            {{ maskToken(extractAppKey(row.properties)) }}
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
            <el-option label="明道云 HAP" value="mingdao_hap" />
          </el-select>
        </el-form-item>
        <el-form-item label="明道云实例 URL">
          <el-input v-model="form.baseUrl" placeholder="https://api.mingdao.com" />
        </el-form-item>
        <el-form-item label="AppKey">
          <el-input v-model="form.appKey" placeholder="输入明道云应用 AppKey" />
        </el-form-item>
        <el-form-item label="Sign">
          <el-input v-model="form.appSecret" type="password" placeholder="输入明道云应用 Sign" show-password />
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
const form = ref({ name: '', type: 'mingdao_hap', baseUrl: '', appKey: '', appSecret: '' })

function extractBaseUrl(props?: any): string {
  if (!props) return '-'
  if (typeof props === 'object') return props.base_url || '-'
  try {
    const obj = JSON.parse(props)
    return obj.base_url || '-'
  } catch { return '-' }
}

function extractAppKey(props?: any): string {
  if (!props) return ''
  if (typeof props === 'object') return props.app_key || ''
  try {
    const obj = JSON.parse(props)
    return obj.app_key || ''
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
    const props = parseProperties(row.properties)
    form.value = {
      name: row.name,
      type: row.type,
      baseUrl: props.base_url || '',
      appKey: props.app_key || '',
      appSecret: props.app_secret || ''
    }
  } else {
    editingId.value = ''
    form.value = { name: '', type: 'mingdao_hap', baseUrl: '', appKey: '', appSecret: '' }
  }
  dialogVisible.value = true
}

function parseProperties(props?: any): Record<string, string> {
  if (!props) return {}
  if (typeof props === 'object') return props
  try {
    return JSON.parse(props)
  } catch { return {} }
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
  if (!form.value.appKey) {
    ElMessage.warning('请输入 AppKey')
    return
  }
  if (!form.value.appSecret) {
    ElMessage.warning('请输入 Sign')
    return
  }

  // 组装 JSON 属性
  const properties = JSON.stringify({
    app_key: form.value.appKey,
    app_secret: form.value.appSecret,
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
