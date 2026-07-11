<template>
  <el-container class="layout">
    <el-aside width="226px" class="aside">
      <div class="brand">
        <div class="brand-icon">MES</div>
        <div>
          <div class="brand-title">吸尘器生产</div>
          <div class="brand-sub">MES 系统</div>
        </div>
      </div>
      <el-menu :default-active="route.path" router class="menu" background-color="#17233d" text-color="#cfd8e3" active-text-color="#ffffff">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <strong>吸尘器生产 MES 系统</strong>
          <el-tag type="info" effect="plain">{{ route.meta.title || '后台管理' }}</el-tag>
        </div>
        <div class="header-right">
          <span class="user-text">{{ auth.empName || auth.username || '-' }}</span>
          <el-tag type="primary">{{ auth.roleName || roleMap[auth.role] || '-' }}</el-tag>
          <el-button size="small" type="danger" plain @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearAuth, getAuth } from '../store/auth'
import { roleMap } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = reactive(getAuth())

const allMenus = {
  1: [
    { title: '我的工单', path: '/my-work-orders', icon: 'Tickets' },
    { title: '工序报工', path: '/produce-work', icon: 'EditPen' },
    { title: '生产记录', path: '/produce-record', icon: 'Document' },
    { title: '设备状态', path: '/equipment', icon: 'Monitor' }
  ],
  2: [
    { title: '待检任务', path: '/pending-quality', icon: 'Clock' },
    { title: '质检登记', path: '/quality-list', icon: 'CircleCheck' },
    { title: '质检统计', path: '/quality-statistics', icon: 'DataAnalysis' }
  ],
  3: [
    { title: '数据看板', path: '/dashboard', icon: 'DataBoard' },
    { title: '员工管理', path: '/employee', icon: 'User' },
    { title: '设备管理', path: '/equipment', icon: 'Monitor' },
    { title: '物料管理', path: '/material', icon: 'Box' },
    { title: '工序管理', path: '/process', icon: 'Operation' },
    { title: '工单管理', path: '/work-order', icon: 'Tickets' },
    { title: '生产记录', path: '/produce-record', icon: 'Document' },
    { title: '质检记录', path: '/quality-list', icon: 'CircleCheck' },
    { title: '入库记录', path: '/storage-list', icon: 'House' }
  ],
  4: [
    { title: '成品入库', path: '/storage-in', icon: 'Van' },
    { title: '库存查询', path: '/storage-list', icon: 'House' },
    { title: '入库汇总', path: '/storage-summary', icon: 'DataAnalysis' }
  ]
}
const menus = computed(() => allMenus[Number(auth.role)] || [])

function logout() {
  clearAuth()
  router.replace('/login')
}
</script>

<style scoped>
.layout { min-height: 100vh; }
.aside { background: #17233d; color: #fff; }
.brand { height: 64px; display: flex; align-items: center; gap: 12px; padding: 0 18px; border-bottom: 1px solid rgba(255,255,255,.08); }
.brand-icon { width: 38px; height: 38px; border-radius: 10px; display: grid; place-items: center; background: #2f80ed; font-weight: 700; }
.brand-title { font-size: 15px; font-weight: 700; }
.brand-sub { margin-top: 3px; color: #aebbd0; font-size: 12px; }
.menu { border-right: 0; }
.header { height: 64px; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; background: #fff; border-bottom: 1px solid #ebeef5; }
.header-left, .header-right { display: flex; align-items: center; gap: 12px; }
.user-text { color: #606266; }
.main { padding: 0; background: #f5f7fb; }
</style>
