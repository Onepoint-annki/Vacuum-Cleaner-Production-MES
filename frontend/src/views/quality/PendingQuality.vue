<template><div class="page"><div class="page-header"><div><h2 class="page-title">待检任务</h2><p class="page-desc">来自生产完成后的待质检产品，点击质检进行登记</p></div><el-button type="primary" :loading="loading" @click="load">刷新</el-button></div><el-card class="page-card"><el-table v-loading="loading" :data="rows" border stripe><el-table-column prop="productSn" label="产品SN" min-width="170"/><el-table-column prop="workOrderId" label="工单ID" width="100"/><el-table-column prop="processId" label="工序ID" width="100"><template #default="s">{{ text(s.row.processId) }}</template></el-table-column><el-table-column prop="finishTime" label="完成时间" min-width="170"><template #default="s">{{ text(s.row.finishTime) }}</template></el-table-column><el-table-column label="操作" fixed="right" width="110"><template #default="s"><el-button size="small" type="primary" @click="openCheck(s.row)">质检</el-button></template></el-table-column><template #empty><span class="table-empty">暂无数据，请先添加数据</span></template></el-table></el-card><QualityDialog v-model="dialogVisible" :task="current" @success="load" /></div></template>
<script setup>
import { ref,onMounted } from 'vue'
import { getPendingQuality } from '../../api/produce'
import { asList,text } from '../../utils/format'
import QualityDialog from './QualityDialog.vue'
const loading=ref(false), rows=ref([]), dialogVisible=ref(false), current=ref({})
async function load(){loading.value=true;try{rows.value=asList(await getPendingQuality())}finally{loading.value=false}}
function openCheck(row){current.value=row;dialogVisible.value=true}
onMounted(load)
</script>
