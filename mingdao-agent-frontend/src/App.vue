<template>
  <el-config-provider :locale="zhCn">
    <router-view />
    <SetupWizard v-model="showWizard" @complete="onWizardComplete" />
  </el-config-provider>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import SetupWizard from '@/components/SetupWizard.vue'
import { getSetupStatus } from '@/api/setup'

const showWizard = ref(false)

onMounted(async () => {
  try {
    const res = await getSetupStatus()
    if (!res.data.configured) {
      showWizard.value = true
    }
  } catch (e) {
    // 后端未启动时忽略
  }
})

function onWizardComplete() {
  showWizard.value = false
}
</script>
