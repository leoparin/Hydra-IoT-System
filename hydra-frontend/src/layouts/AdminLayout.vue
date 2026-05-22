<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Bell, DataBoard, Monitor } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const pageTitle = computed(() => route.meta.title || 'Hydra IoT')

const menuItems = [
  {
    index: '/dashboard',
    title: '监控大屏',
    icon: DataBoard
  },
  {
    index: '/devices',
    title: '设备管理',
    icon: Monitor
  },
  {
    index: '/alarms',
    title: '报警日志',
    icon: Bell
  }
]

function handleSelect(path) {
  router.push(path)
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside class="admin-layout__aside" width="220px">
      <div class="admin-layout__logo">Hydra IoT</div>
      <el-menu
        :default-active="activeMenu"
        background-color="#001529"
        text-color="#cbd5e1"
        active-text-color="#409eff"
        class="admin-layout__menu"
        @select="handleSelect"
      >
        <el-menu-item
          v-for="item in menuItems"
          :key="item.index"
          :index="item.index"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-layout__header">
        <div class="admin-layout__header-title">Hydra IoT</div>
        <div class="admin-layout__header-page">{{ pageTitle }}</div>
      </el-header>

      <el-main class="admin-layout__main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
