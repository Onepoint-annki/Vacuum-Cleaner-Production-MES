import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import MainLayout from '../layout/MainLayout.vue'
import { isLogin, getRole, getDefaultPath } from '../store/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/login/Login.vue'), meta: { public: true } },
  { path: '/', component: MainLayout, redirect: () => getDefaultPath(), children: [
    { path: 'dashboard', component: () => import('../views/dashboard/Dashboard.vue'), meta: { title: '????', roles: [3] } },
    { path: 'employee', component: () => import('../views/employee/EmployeeList.vue'), meta: { title: '????', roles: [3] } },
    { path: 'equipment', component: () => import('../views/equipment/EquipmentList.vue'), meta: { title: '????', roles: [1,3] } },
    { path: 'material', component: () => import('../views/material/MaterialList.vue'), meta: { title: '????', roles: [3] } },
    { path: 'process', component: () => import('../views/process/ProcessList.vue'), meta: { title: '????', roles: [1,3] } },
    { path: 'work-order', component: () => import('../views/workOrder/WorkOrderList.vue'), meta: { title: '????', roles: [1,2,3,4] } },
    { path: 'my-work-orders', component: () => import('../views/workOrder/WorkOrderList.vue'), meta: { title: '????', roles: [1] } },
    { path: 'produce-work', component: () => import('../views/produce/ProduceWork.vue'), meta: { title: '????', roles: [1] } },
    { path: 'produce-record', component: () => import('../views/produce/ProduceRecord.vue'), meta: { title: '????', roles: [1,3] } },
    { path: 'pending-quality', component: () => import('../views/quality/PendingQuality.vue'), meta: { title: '????', roles: [2] } },
    { path: 'quality-list', component: () => import('../views/quality/QualityList.vue'), meta: { title: '????', roles: [2,3] } },
    { path: 'quality-statistics', component: () => import('../views/quality/QualityStatistics.vue'), meta: { title: '????', roles: [2,3] } },
    { path: 'storage-in', component: () => import('../views/storage/StorageIn.vue'), meta: { title: '????', roles: [4] } },
    { path: 'storage-list', component: () => import('../views/storage/StorageList.vue'), meta: { title: '????/????', roles: [3,4] } },
    { path: 'storage-summary', component: () => import('../views/storage/StorageSummary.vue'), meta: { title: '????', roles: [3,4] } }
  ]},
  { path: '/:pathMatch(.*)*', redirect: '/' }
]
const router = createRouter({ history: createWebHistory(), routes })
router.beforeEach((to) => { if (to.meta.public) { if (to.path === '/login' && isLogin()) return getDefaultPath(); return true } if (!isLogin()) return { path:'/login', query:{ redirect:to.fullPath } }; const role=getRole(); if (to.meta.roles && !to.meta.roles.includes(role)) { ElMessage.error('????????????'); return getDefaultPath(role) } return true })
export default router
