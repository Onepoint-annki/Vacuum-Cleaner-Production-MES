<template>
  <div class="page">
    <div class="page-header"><div><h2 class="page-title">数据看板</h2><p class="page-desc">自动汇总工单、产量、待检、设备和库存预警，并生成可视化图表</p></div><el-button type="primary" @click="load">刷新</el-button></div>
    <div class="stat-grid">
      <div class="stat-card" v-for="item in cards" :key="item.label"><div class="stat-label">{{ item.label }}</div><div class="stat-value">{{ item.value }}</div></div>
    </div>
    <div class="two-col chart-row">
      <el-card header="自动生成图表：核心指标柱状图"><div ref="barRef" class="chart"></div></el-card>
      <el-card header="自动生成图表：任务占比饼图"><div ref="pieRef" class="chart"></div></el-card>
    </div>
  </div>
</template>
<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getDashboardSummary } from '../../api/dashboard'
const data = ref({}); const barRef = ref(); const pieRef = ref(); let barChart, pieChart
const cards = computed(() => [
  { label: '工单总数', value: data.value.workOrderTotal ?? 0 }, { label: '生产中工单', value: data.value.runningWorkOrderTotal ?? 0 },
  { label: '今日完成产量', value: data.value.todayProduceTotal ?? 0 }, { label: '待检任务', value: data.value.pendingQualityTotal ?? 0 },
  { label: '故障设备', value: data.value.equipmentFaultTotal ?? 0 }, { label: '低库存物料', value: data.value.materialLowStockTotal ?? 0 }
])
function render() { nextTick(() => { const names = cards.value.map(i=>i.label); const values = cards.value.map(i=>Number(i.value)||0); barChart = barChart || echarts.init(barRef.value); pieChart = pieChart || echarts.init(pieRef.value); barChart.setOption({ tooltip:{}, xAxis:{ type:'category', data:names, axisLabel:{ rotate:25 } }, yAxis:{ type:'value' }, series:[{ name:'数量', type:'bar', data:values, itemStyle:{ color:'#409eff' } }] }); pieChart.setOption({ tooltip:{ trigger:'item' }, legend:{ bottom:0 }, series:[{ name:'指标占比', type:'pie', radius:['35%','65%'], data:cards.value.filter(i=>Number(i.value)>0).map(i=>({name:i.label,value:i.value})) }] }) }) }
async function load(){ data.value = await getDashboardSummary() || {}; render() }
onMounted(load)
</script>
<style scoped>.chart-row{margin-top:16px}.chart{height:360px}</style>
