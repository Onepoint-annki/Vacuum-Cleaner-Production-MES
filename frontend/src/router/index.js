import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import MainLayout from '../layout/MainLayout.vue'
import { isLogin, getRole, getDefaultPath } from '../store/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/login/Login.vue'), meta: { public: true } },
  { path: '/', component: MainLayout, redirect: () => getDefaultPath(), children: [
    { path: 'dashboard', name: 'dashboard', component: () => import('../views/dashboard/Dashboard.vue'), meta: { title: '数据看板', roles: [3] } },
    { path: 'employee', name: 'employee', component: () => import('../views/employee/EmployeeList.vue'), meta: { title: '员工管理', roles: [3] } },
    { path: 'equipment', name: 'equipment', component: () => import('../views/equipment/EquipmentList.vue'), meta: { title: '设备管理', roles: [1, 3] } },
    { path: 'material', name: 'material', component: () => import('../views/material/MaterialList.vue'), meta: { title: '物料管理', roles: [3] } },
    { path: 'process', name: 'process', component: () => import('../views/process/ProcessList.vue'), meta: { title: '工序管理', roles: [1, 3] } },
    { path: 'work-order', name: 'workOrder', component: () => import('../views/workOrder/WorkOrderList.vue'), meta: { title: '工单管理', roles: [1, 2, 3, 4] } },
    { path: 'my-work-orders', name: 'myWorkOrders', component: () => import('../views/workOrder/WorkOrderList.vue'), meta: { title: '我的工单', roles: [1] } },
    { path: 'produce-work', name: 'produceWork', component: () => import('../views/produce/ProduceWork.vue'), meta: { title: '生产报工', roles: [1] } },
    { path: 'produce-record', name: 'produceRecord', component: () => import('../views/produce/ProduceRecord.vue'), meta: { title: '生产记录', roles: [1, 3] } },
    { path: 'production-exception', name: 'productionException', component: () => import('../views/produce/ProductionException.vue'), meta: { title: '异常上报', roles: [1] } },
    { path: 'production-exception-manage', name: 'productionExceptionManage', component: () => import('../views/produce/ProductionExceptionManage.vue'), meta: { title: '异常管理', roles: [3] } },
    { path: 'rework-task', name: 'reworkTask', component: () => import('../views/produce/ReworkTask.vue'), meta: { title: '返工任务', roles: [1, 2, 3] } },
    { path: 'pending-quality', name: 'pendingQuality', component: () => import('../views/quality/PendingQuality.vue'), meta: { title: '待检产品', roles: [2] } },
    { path: 'quality-list', name: 'qualityList', component: () => import('../views/quality/QualityList.vue'), meta: { title: '质检记录', roles: [2, 3] } },
    { path: 'quality-statistics', name: 'qualityStatistics', component: () => import('../views/quality/QualityStatistics.vue'), meta: { title: '质检统计', roles: [2] } },
    { path: 'rework-manage', name: 'reworkManage', component: () => import('../views/quality/ReworkManage.vue'), meta: { title: '返工管理', roles: [2] } },
    { path: 'storage/pending-in', alias: '/storage-in', name: 'storagePendingIn', component: () => import('../views/storage/StorageIn.vue'), meta: { title: '成品入库', roles: [4] } },
    { path: 'storage-out', name: 'storageOut', component: () => import('../views/storage/StorageOut.vue'), meta: { title: '产品出库', roles: [4] } },
    { path: 'storage-list', name: 'storageList', component: () => import('../views/storage/StorageList.vue'), meta: { title: '库存列表/编辑', roles: [3, 4] } },
    { path: 'storage-summary', name: 'storageSummary', component: () => import('../views/storage/StorageSummary.vue'), meta: { title: '库存汇总', roles: [4] } },
    { path: 'inventory-movement', name: 'inventoryMovement', component: () => import('../views/storage/InventoryMovement.vue'), meta: { title: '库存流水', roles: [3, 4] } }
  ]},
  { path: '/:pathMatch(.*)*', redirect: '/' }
]
const router = createRouter({ history: createWebHistory(), routes })
router.beforeEach((to) => { if (to.meta.public) { if (to.path === '/login' && isLogin()) return getDefaultPath(); return true } if (!isLogin()) return { path: '/login', query: { redirect: to.fullPath } }; const role = getRole(); const roles = to.meta.roles; if (roles && !roles.includes(role)) { ElMessage.error('当前账号无权限访问该页面'); return getDefaultPath(role) } return true })
export default router
