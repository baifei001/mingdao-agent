import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import AppLayout from '@/common/layout/AppLayout.vue'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: AppLayout,
    redirect: '/migration',
    children: [
      {
        path: 'migration',
        name: 'MigrationHome',
        component: () => import('@/plugins/migration/views/MigrationHome.vue'),
        meta: { title: '表结构迁移' }
      },
      {
        path: 'migration/history',
        name: 'MigrationHistory',
        component: () => import('@/plugins/migration/views/MigrationHistory.vue'),
        meta: { title: '迁移历史' }
      },
      {
        path: 'migration/delete',
        name: 'DeleteWorksheet',
        component: () => import('@/plugins/migration/views/DeleteWorksheet.vue'),
        meta: { title: '删除工作表' }
      },
      {
        path: 'credentials',
        name: 'Credentials',
        component: () => import('@/views/Credentials.vue'),
        meta: { title: '凭证管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
