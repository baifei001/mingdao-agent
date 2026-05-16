<template>
  <el-container class="app-layout">
    <el-aside width="220px" class="app-sidebar">
      <div class="logo">
        <h2>明道云 Agent</h2>
      </div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#001529"
        text-color="#ffffffa6"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/migration">
          <el-icon><Document /></el-icon>
          <span>表结构迁移</span>
        </el-menu-item>
        <el-menu-item index="/migration/history">
          <el-icon><Clock /></el-icon>
          <span>迁移历史</span>
        </el-menu-item>
        <el-menu-item index="/migration/delete">
          <el-icon><Delete /></el-icon>
          <span>删除工作表</span>
        </el-menu-item>
        <el-menu-item index="/credentials">
          <el-icon><Key /></el-icon>
          <span>凭证管理</span>
        </el-menu-item>
      </el-menu>
      <div class="sidebar-footer">
        <el-button text class="setup-btn" @click="showWizard = true">
          <el-icon><Setting /></el-icon>
          <span>重新配置</span>
        </el-button>
      </div>
    </el-aside>
    <el-container>
      <el-header class="app-header">
        <h3>{{ route.meta.title }}</h3>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
    <SetupWizard v-model="showWizard" />
  </el-container>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { Document, Clock, Key, Setting, Delete } from '@element-plus/icons-vue'
import SetupWizard from '@/components/SetupWizard.vue'

const route = useRoute()
const showWizard = ref(false)
</script>

<style scoped>
.app-layout {
  height: 100vh;
}
.app-sidebar {
  background-color: #001529;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo h2 {
  color: #fff;
  font-size: 18px;
  margin: 0;
}
.sidebar-footer {
  margin-top: auto;
  padding: 12px;
  border-top: 1px solid #ffffff1a;
}
.setup-btn {
  width: 100%;
  color: #ffffffa6 !important;
  justify-content: flex-start;
  gap: 8px;
}
.setup-btn:hover {
  color: #fff !important;
}
.app-header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  padding: 0 24px;
}
.app-main {
  background: #f0f2f5;
  padding: 24px;
}
</style>
