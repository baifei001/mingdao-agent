<template>
  <el-dialog
    v-model="visible"
    title="明道云 Agent 初始配置"
    width="560px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
    center
  >
    <!-- 步骤条 -->
    <el-steps :active="currentStep" finish-status="success" align-center class="wizard-steps">
      <el-step title="连接信息" />
      <el-step title="测试连接" />
      <el-step title="完成" />
    </el-steps>

    <!-- 步骤1：连接信息 -->
    <div v-if="currentStep === 0" class="step-content">
      <el-form :model="form" label-width="100px" label-position="top">
        <el-form-item label="连接名称">
          <el-input v-model="form.name" placeholder="例如：生产环境、测试环境" />
        </el-form-item>
        <el-form-item label="明道云实例 URL">
          <el-input v-model="form.baseUrl" placeholder="例如：https://your-company.mingdaoyun.cn">
            <template #prefix>
              <el-icon><Link /></el-icon>
            </template>
          </el-input>
          <div class="field-hint">
            <p>输入你的明道云访问地址，不带末尾斜杠</p>
            <p style="color: #e6a23c; margin-top: 4px;">
              注意：不要填写 www.mingdao.com（那是官网），请填写你自己企业的实例地址
            </p>
            <p style="color: #909399; margin-top: 2px;">
              例如：https://acme.mingdaoyun.cn 或 https://your-domain.com
            </p>
          </div>
        </el-form-item>
        <el-form-item label="AppKey">
          <el-input v-model="form.appKey" placeholder="输入明道云应用 AppKey">
            <template #prefix>
              <el-icon><Key /></el-icon>
            </template>
          </el-input>
          <div class="field-hint">在明道云后台 → 系统管理 → 开放接口 中获取</div>
        </el-form-item>
        <el-form-item label="AppSecret">
          <el-input v-model="form.appSecret" type="password" placeholder="输入明道云应用 AppSecret" show-password>
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
          <div class="field-hint">用于生成 API 请求签名，请妥善保管</div>
        </el-form-item>
      </el-form>
    </div>

    <!-- 步骤2：测试连接 -->
    <div v-if="currentStep === 1" class="step-content">
      <div v-if="testing" class="test-loading">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p>正在测试连接...</p>
      </div>
      <div v-else-if="testResult" class="test-result">
        <el-result
          :icon="testResult.success ? 'success' : 'error'"
          :title="testResult.success ? '连接成功' : '连接失败'"
          :sub-title="testResult.message"
        >
          <template v-if="testResult.success" #extra>
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="应用数量">{{ testResult.appCount }}</el-descriptions-item>
              <el-descriptions-item label="字段类型">{{ testResult.fieldTypeCount }} 种</el-descriptions-item>
            </el-descriptions>
          </template>
          <template v-else #extra>
            <el-button type="primary" @click="currentStep = 0">返回修改</el-button>
          </template>
        </el-result>
      </div>
    </div>

    <!-- 步骤3：完成 -->
    <div v-if="currentStep === 2" class="step-content">
      <el-result icon="success" title="配置完成" sub-title="明道云连接已保存，正在进入系统...">
      </el-result>
    </div>

    <template #footer>
      <div class="wizard-footer">
        <el-button v-if="currentStep === 0" @click="handleSkip">跳过</el-button>
        <div v-else></div>
        <div class="footer-right">
          <el-button v-if="currentStep > 0 && currentStep < 2" @click="currentStep--">上一步</el-button>
          <el-button
            v-if="currentStep === 0"
            type="primary"
            :disabled="!canProceed"
            @click="goToTest"
          >
            下一步
          </el-button>
          <el-button
            v-if="currentStep === 1 && testResult?.success"
            type="primary"
            @click="handleSave"
            :loading="saving"
          >
            保存并进入
          </el-button>
          <el-button
            v-if="currentStep === 2"
            type="primary"
            @click="handleComplete"
          >
            进入系统
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Link, Key, Lock, Loading } from '@element-plus/icons-vue'
import { testConnection, saveSetup, type TestResult } from '@/api/setup'
import { ElMessage } from 'element-plus'

const visible = defineModel<boolean>({ default: false })
const emit = defineEmits<{ complete: [] }>()

const currentStep = ref(0)
const form = ref({ name: '默认连接', baseUrl: '', appKey: '', appSecret: '' })
const testing = ref(false)
const testResult = ref<TestResult | null>(null)
const saving = ref(false)

const canProceed = computed(() => {
  return form.value.baseUrl.trim() !== '' && form.value.appKey.trim() !== '' && form.value.appSecret.trim() !== ''
})

async function goToTest() {
  currentStep.value = 1
  testing.value = true
  testResult.value = null
  try {
    const res = await testConnection({
      baseUrl: form.value.baseUrl.trim(),
      appKey: form.value.appKey.trim(),
      appSecret: form.value.appSecret.trim()
    })
    testResult.value = res.data
  } catch (e) {
    testResult.value = { success: false, message: '网络请求失败' }
  } finally {
    testing.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    await saveSetup({
      name: form.value.name || '默认连接',
      baseUrl: form.value.baseUrl.trim(),
      appKey: form.value.appKey.trim(),
      appSecret: form.value.appSecret.trim()
    })
    currentStep.value = 2
    ElMessage.success('配置已保存')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

function handleSkip() {
  visible.value = false
  emit('complete')
}

function handleComplete() {
  visible.value = false
  emit('complete')
}
</script>

<style scoped>
.wizard-steps {
  margin-bottom: 24px;
}
.step-content {
  min-height: 200px;
  padding: 0 12px;
}
.field-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.test-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  color: #409eff;
}
.test-loading p {
  margin-top: 12px;
  color: #606266;
}
.wizard-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.footer-right {
  display: flex;
  gap: 8px;
}
</style>
