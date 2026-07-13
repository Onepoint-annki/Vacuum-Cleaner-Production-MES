<template>
  <div class="page">
    <div class="page-header">
      <div><h2 class="page-title">质检统计</h2><p class="page-desc">统计质检结果、合格率和主要缺陷分布</p></div>
      <el-button type="primary" :icon="Refresh" @click="load">刷新</el-button>
    </div>
    <div class="stat-grid">
      <div class="stat-card"><div class="stat-label">质检总数</div><div class="stat-value">{{ stat.total||0 }}</div></div>
      <div class="stat-card"><div class="stat-label">合格数量</div><div class="stat-value">{{ stat.pass||0 }}</div></div>
      <div class="stat-card"><div class="stat-label">不合格数量</div><div class="stat-value">{{ stat.fail||0 }}</div></div>
      <div class="stat-card"><div class="stat-label">合格率</div><div class="stat-value">{{ stat.passRate||0 }}%</div></div>
    </div>
    <div class="two-col chart-row">
      <el-card class="chart-card" header="质检结果占比"><div ref="pieRef" class="chart pie-chart"></div></el-card>
      <el-card class="chart-card" header="主要缺陷分布"><div ref="barRef" class="chart"></div></el-card>
    </div>
  </div>
</template>
<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getQualityStatistics } from '../../api/quality'
const stat=ref({}),pieRef=ref(),barRef=ref(); let pie,bar
function resizeCharts(){ pie?.resize(); bar?.resize() }
async function load(){stat.value=await getQualityStatistics()||{}; render()}
function render(){nextTick(()=>{
  pie=pie||echarts.init(pieRef.value);bar=bar||echarts.init(barRef.value)
  pie.setOption({ color:['#10b981','#ef4444'], tooltip:{trigger:'item', formatter:'{b}<br/>数量：{c}<br/>占比：{d}%'}, legend:{bottom:0,left:'center',itemWidth:10,itemHeight:10,textStyle:{color:'#475569',fontSize:12}}, series:[{name:'质检结果',type:'pie',radius:['34%','58%'],center:['50%','45%'],avoidLabelOverlap:true, label:{formatter:'{b}\n{d}%',fontSize:12,lineHeight:16,width:90,overflow:'break'},labelLine:{length:14,length2:10}, data:[{name:'合格',value:stat.value.pass||0},{name:'不合格',value:stat.value.fail||0}]}] })
  const top=stat.value.defectTop||[]
  bar.setOption({tooltip:{trigger:'axis',axisPointer:{type:'shadow'}},grid:{left:48,right:24,top:32,bottom:68},xAxis:{type:'category',data:top.map(i=>i.defectDesc||'空'),axisLabel:{rotate:22,color:'#64748b',fontSize:12}},yAxis:{type:'value',axisLabel:{color:'#64748b'},splitLine:{lineStyle:{color:'#edf2f7'}}},series:[{name:'数量',type:'bar',barMaxWidth:42,data:top.map(i=>i.total||0),itemStyle:{color:'#ef4444',borderRadius:[8,8,0,0]}}]})
  resizeCharts()
})}
onMounted(()=>{load(); window.addEventListener('resize', resizeCharts)})
onBeforeUnmount(()=>{window.removeEventListener('resize', resizeCharts); pie?.dispose(); bar?.dispose()})
</script><style scoped>.chart-row{margin-top:16px}.chart{height:390px}.pie-chart{height:430px}</style>
