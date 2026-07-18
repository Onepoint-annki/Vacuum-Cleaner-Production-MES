<template>
  <el-container class="layout">
    <el-aside width="226px" class="aside">
      <div class="brand"><div class="brand-icon">MES</div><div><div class="brand-title">吸尘器生产</div><div class="brand-sub">MES 系统</div></div></div>
      <el-menu :default-active="route.path" router class="menu" background-color="#17233d" text-color="#cfd8e3" active-text-color="#ffffff">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path"><el-icon><component :is="item.icon" /></el-icon><span>{{ item.title }}</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left"><strong>吸尘器生产 MES 系统</strong><el-tag type="info" effect="plain">{{ route.meta.title || '后台管理' }}</el-tag></div>
        <div class="header-right"><span class="user-text">{{ auth.empName || auth.empNo || '空' }}</span><el-tag type="primary">{{ auth.roleName || roleMap[auth.role] || '空' }}</el-tag><el-button size="small" type="danger" plain @click="logout">退出登录</el-button></div>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clearAuth, getAuth } from '../store/auth'
const route = useRoute(), router = useRouter(), auth = computed(() => getAuth())
const roleMap = { 1: '操作工', 2: '质检员', 3: '管理员', 4: '仓管员' }
const allMenus = {
  1: [{ title: '我的工单', path: '/my-work-orders', icon: 'Tickets' }, { title: '生产报工', path: '/produce-work', icon: 'Operation' }, { title: '生产记录', path: '/produce-record', icon: 'Document' }, { title: '异常上报', path: '/production-exception', icon: 'Warning' }, { title: '返工任务', path: '/rework-task', icon: 'RefreshLeft' }, { title: '设备状态', path: '/equipment', icon: 'Monitor' }],
  2: [{ title: '待检任务', path: '/pending-quality', icon: 'Clock' }, { title: '质检记录', path: '/quality-list', icon: 'CircleCheck' }, { title: '返工任务', path: '/rework-task', icon: 'RefreshLeft' }, { title: '返工管理', path: '/rework-manage', icon: 'EditPen' }, { title: '质检统计', path: '/quality-statistics', icon: 'DataAnalysis' }],
  3: [{ title: '数据看板', path: '/dashboard', icon: 'DataBoard' }, { title: '员工管理', path: '/employee', icon: 'User' }, { title: '设备管理', path: '/equipment', icon: 'Monitor' }, { title: '物料管理', path: '/material', icon: 'Box' }, { title: '工序管理', path: '/process', icon: 'Operation' }, { title: '工单管理', path: '/work-order', icon: 'Tickets' }, { title: '生产记录', path: '/produce-record', icon: 'Document' }, { title: '异常管理', path: '/production-exception-manage', icon: 'Warning' }, { title: '质检记录', path: '/quality-list', icon: 'CircleCheck' }, { title: '库存列表', path: '/storage-list', icon: 'House' }, { title: '库存流水', path: '/inventory-movement', icon: 'DataLine' }],
  4: [{ title: '成品入库', path: '/storage/pending-in', icon: 'House' }, { title: '产品出库', path: '/storage-out', icon: 'TakeawayBox' }, { title: '库存列表', path: '/storage-list', icon: 'List' }, { title: '库存汇总', path: '/storage-summary', icon: 'DataLine' }, { title: '库存流水', path: '/inventory-movement', icon: 'Tickets' }]
}
const menus = computed(() => allMenus[Number(auth.value.role)] || [])
function logout() { clearAuth(); router.replace('/login') }
</script>
<style scoped>
.layout { min-height: 100vh; } .aside { background: linear-gradient(180deg,#15233d,#0f1b31); color: #fff; box-shadow: 4px 0 18px rgba(15,27,49,.12); } .brand { height: 68px; display: flex; align-items: center; gap: 12px; padding: 0 16px; border-bottom: 1px solid rgba(255,255,255,.08); } .brand-icon { width: 40px; height: 40px; border-radius: 12px; display: grid; place-items: center; background: linear-gradient(135deg,#3b82f6,#06b6d4); font-weight: 800; box-shadow: 0 8px 18px rgba(37,99,235,.28); } .brand-title { font-size: 15px; font-weight: 700; } .brand-sub { margin-top: 3px; color: #aebbd0; font-size: 12px; } .menu { border-right: 0; padding: 8px; } .menu :deep(.el-menu-item) { border-radius: 10px; margin: 4px 0; } .menu :deep(.el-menu-item.is-active) { background: rgba(47,128,237,.95); } .header { height: 64px; display: flex; align-items: center; justify-content: space-between; padding: 0 22px; background: rgba(255,255,255,.92); backdrop-filter: blur(10px); border-bottom: 1px solid #e8edf5; box-shadow: 0 2px 10px rgba(31,45,61,.03); } .header-left,.header-right { display: flex; align-items: center; gap: 12px; } .user-text { color: #475569; display: inline-flex; align-items: center; gap: 5px; } .main { padding: 0; background: #f3f6fb; }
</style>
