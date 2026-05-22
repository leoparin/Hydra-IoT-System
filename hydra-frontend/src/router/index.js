import { createRouter, createWebHistory } from 'vue-router'

import AdminLayout from '../layouts/AdminLayout.vue'
import AlarmLogView from '../views/AlarmLogView.vue'
import DashboardView from '../views/DashboardView.vue'
import DeviceManagementView from '../views/DeviceManagementView.vue'

const routes = [
  {
    path: '/',
    component: AdminLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView,
        meta: {
          title: '监控大屏'
        }
      },
      {
        path: 'devices',
        name: 'devices',
        component: DeviceManagementView,
        meta: {
          title: '设备管理'
        }
      },
      {
        path: 'alarms',
        name: 'alarms',
        component: AlarmLogView,
        meta: {
          title: '报警日志'
        }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
