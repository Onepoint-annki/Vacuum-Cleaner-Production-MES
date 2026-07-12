<template>
  <el-container class="layout">
    <el-aside width="226px" class="aside">
      <div class="brand"><div class="brand-icon">MES</div><div><div class="brand-title">?????</div><div class="brand-sub">MES ??</div></div></div>
      <el-menu :default-active="route.path" router class="menu" background-color="#17233d" text-color="#cfd8e3" active-text-color="#ffffff">
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path"><el-icon><component :is="item.icon" /></el-icon><span>{{ item.title }}</span></el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header"><div class="header-left"><strong>????? MES ??</strong><el-tag type="info" effect="plain">{{ route.meta.title || '????' }}</el-tag></div><div class="header-right"><span class="user-text">{{ auth.empName || auth.empNo || '?' }}</span><el-tag type="primary">{{ roleMap[auth.role] || '?' }}</el-tag><el-button size="small" type="danger" plain @click="logout">????</el-button></div></el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataBoard, User, Monitor, Box, Operation, Tickets, EditPen, List, Checked, Van, House } from '@element-plus/icons-vue'
import { clearAuth, getAuth, getRole } from '../store/auth'
import { roleMap } from '../utils/format'
const route=useRoute(), router=useRouter(), auth=computed(()=>getAuth())
const allMenus=[
  { path:'/dashboard', title:'????', roles:[3], icon:DataBoard }, { path:'/employee', title:'????', roles:[3], icon:User },
  { path:'/equipment', title:'????', roles:[1,3], icon:Monitor }, { path:'/material', title:'????', roles:[3], icon:Box },
  { path:'/process', title:'????', roles:[1,3], icon:Operation }, { path:'/work-order', title:'????', roles:[2,3,4], icon:Tickets },
  { path:'/my-work-orders', title:'????', roles:[1], icon:Tickets }, { path:'/produce-work', title:'????', roles:[1], icon:EditPen },
  { path:'/produce-record', title:'????', roles:[1,3], icon:List }, { path:'/pending-quality', title:'????', roles:[2], icon:Checked },
  { path:'/quality-list', title:'????', roles:[2,3], icon:Checked }, { path:'/quality-statistics', title:'????', roles:[2,3], icon:DataBoard },
  { path:'/storage-in', title:'????', roles:[4], icon:Van }, { path:'/storage-list', title:'????/????', roles:[3,4], icon:House }, { path:'/storage-summary', title:'????', roles:[3,4], icon:DataBoard }
]
const menus=computed(()=>allMenus.filter(m=>m.roles.includes(getRole())))
function logout(){ clearAuth(); router.replace('/login') }
</script>
<style scoped>
.layout{min-height:100vh}.aside{background:#17233d;color:#fff}.brand{height:64px;display:flex;align-items:center;gap:10px;padding:0 18px;border-bottom:1px solid rgba(255,255,255,.08)}.brand-icon{width:38px;height:38px;border-radius:8px;background:#409eff;display:flex;align-items:center;justify-content:center;font-weight:700}.brand-title{font-weight:700}.brand-sub{font-size:12px;color:#aab6c7}.menu{border-right:none}.header{display:flex;align-items:center;justify-content:space-between;background:#fff;border-bottom:1px solid #ebeef5}.header-left,.header-right{display:flex;align-items:center;gap:12px}.user-text{color:#606266}.main{padding:0;background:#f5f7fb}
</style>
