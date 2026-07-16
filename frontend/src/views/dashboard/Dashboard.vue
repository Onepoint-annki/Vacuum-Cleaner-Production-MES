<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">数据看板</h2>
        <p class="page-desc">汇总工单、产量、待检、设备和库存预警，辅助快速掌握生产状态</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="stat-grid">
      <div class="stat-card dashboard-link" v-for="item in cards" :key="item.type" @click="goDetail(item.type)">
        <div class="stat-label">{{ item.label }}</div>
        <div class="stat-value">{{ item.value }}</div><div class="stat-hint">点击查看详情</div>
      </div>
    </div>
    <div class="chart-row">
      <el-card class="chart-card" header="核心指标趋势">
        <div ref="barRef" class="chart"></div>
      </el-card>
    </div>
  </div>
</template>
<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getDashboardSummary } from '../../api/dashboard'

const router = useRouter()
const data = ref({})
const barRef = ref()
let barChart
const colors = ['#2563eb', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444', '#f97316']
const cards = computed(() => [
  { type: 'workOrderTotal', label: '工单总数', value: data.value.workOrderTotal ?? 0 },
  { type: 'runningWorkOrderTotal', label: '生产中工单', value: data.value.runningWorkOrderTotal ?? 0 },
  { type: 'todayProduceTotal', label: '今日完成产量', value: data.value.todayProduceTotal ?? 0 },
  { type: 'pendingQualityTotal', label: '待检任务', value: data.value.pendingQualityTotal ?? 0 },
  { type: 'equipmentFaultTotal', label: '故障设备', value: data.value.equipmentFaultTotal ?? 0 },
  { type: 'materialLowStockTotal', label: '低库存物料', value: data.value.materialLowStockTotal ?? 0 }
])
function resizeCharts(){ barChart?.resize() }
function todayText(){
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
function goDetail(type){
  if (type === 'materialLowStockTotal') {
    router.push({ path: '/material', query: { lowStock: '1' } })
    return
  }
  if (type === 'equipmentFaultTotal') {
    router.push({ path: '/equipment', query: { status: '2' } })
    return
  }
  if (type === 'runningWorkOrderTotal') {
    router.push({ path: '/work-order', query: { status: '1' } })
    return
  }
  const query = { type }
  if (type === 'todayProduceTotal') {
    const today = todayText()
    query.startDate = today
    query.endDate = today
  }
  router.push({ path: '/dashboard-detail', query })
}
function bindChartClick(){
  barChart.off('click')
  barChart.on('click', params => {
    const item = cards.value[params.dataIndex]
    if (item) goDetail(item.type)
  })
}
function render() {
  nextTick(() => {
    const names = cards.value.map(i=>i.label)
    const values = cards.value.map(i=>Number(i.value)||0)
    barChart = barChart || echarts.init(barRef.value)
    barChart.setOption({ color: colors, grid: { left: 48, right: 24, top: 32, bottom: 58 }, tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } }, xAxis: { type:'category', data:names, axisLabel:{ rotate:18, color:'#64748b', fontSize:12 } }, yAxis: { type:'value', axisLabel:{ color:'#64748b' }, splitLine:{ lineStyle:{ color:'#edf2f7' } } }, series:[{ name:'数量', type:'bar', data:values, barMaxWidth: 42, itemStyle:{ borderRadius:[8,8,0,0] } }] })
    bindChartClick()
    resizeCharts()
  })
}
async function load(){ data.value = await getDashboardSummary() || {}; render() }
onMounted(()=>{ load(); window.addEventListener('resize', resizeCharts) })
onBeforeUnmount(()=>{ window.removeEventListener('resize', resizeCharts); barChart?.dispose() })
</script>
<style scoped>.chart-row{margin-top:16px}.chart{height:390px}.dashboard-link{cursor:pointer;transition:transform .16s ease,box-shadow .16s ease}.dashboard-link:hover{transform:translateY(-2px);box-shadow:0 12px 28px rgba(15,23,42,.12)}.stat-hint{margin-top:8px;color:#94a3b8;font-size:12px}</style>
