<template><div class="page"><div class="page-header"><div><h2 class="page-title">????</h2><p class="page-desc">??????????????????????</p></div><el-button @click="load">??</el-button></div>
  <div class="stat-grid"><div class="stat-card" v-for="c in cards" :key="c.label"><div class="stat-label">{{ c.label }}</div><div class="stat-value">{{ text(c.value) }}</div></div></div>
  <el-card class="page-card chart-card"><template #header>????</template><div ref="chartRef" class="chart"></div></el-card>
</div></template>
<script setup>
import { computed, onMounted, onBeforeUnmount, ref, nextTick } from 'vue'; import * as echarts from 'echarts'; import { getDashboardSummary } from '../../api/dashboard'; import { text } from '../../utils/format'
const summary=ref({}), chartRef=ref(); let chart
const labelMap={workOrderCount:'????',orderCount:'????',todayOutput:'????',pendingQuality:'?????',faultEquipment:'?????',lowStock:'?????',producingOrderCount:'?????',finishedOrderCount:'?????',employeeCount:'????',equipmentCount:'????',materialCount:'????'}
const cards=computed(()=>Object.entries(summary.value||{}).filter(([,v])=>typeof v!=='object').map(([k,v])=>({label:labelMap[k]||k,value:v})))
async function load(){ summary.value=await getDashboardSummary() || {}; await nextTick(); render() }
function render(){ if(!chartRef.value) return; chart ||= echarts.init(chartRef.value); const data=cards.value.map(i=>({name:i.label,value:Number(i.value)||0})); chart.setOption({tooltip:{trigger:'axis'},xAxis:{type:'category',data:data.map(i=>i.name),axisLabel:{interval:0,rotate:20}},yAxis:{type:'value',name:'??'},series:[{type:'bar',name:'??',data:data.map(i=>i.value),itemStyle:{color:'#409eff'}}],grid:{left:40,right:20,bottom:80,top:30}}) }
onMounted(load); onBeforeUnmount(()=>chart?.dispose())
</script><style scoped>.chart-card{margin-top:16px}.chart{height:360px}</style>
