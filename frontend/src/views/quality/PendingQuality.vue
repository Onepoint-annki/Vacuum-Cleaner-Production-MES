<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">待检任务</h2>
        <p class="page-desc">包含生产完工后的初检任务，以及返工完成后的复检任务</p>
      </div>
      <el-button @click="loadAll">刷新</el-button>
    </div>
    <el-card class="page-card">
      <div class="toolbar"><el-input v-model.trim="query.keyword" clearable placeholder="产品SN/工单/工序/员工" style="width:260px"/><el-button type="primary" @click="loadAll">查询</el-button><el-button @click="resetQuery">重置</el-button></div>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="生产初检" name="initial">
          <el-table :data="rows" border><el-table-column prop="productSn" label="产品SN"/><el-table-column prop="orderNo" label="工单编号"/><el-table-column prop="processName" label="工序"/><el-table-column prop="employeeName" label="生产员工"/><el-table-column label="完成时间"><template #default="s">{{ text(s.row.endTime) }}</template></el-table-column><el-table-column label="操作" width="130"><template #default="s"><el-button size="small" type="primary" @click="openCheck(s.row)">质检登记</el-button></template></el-table-column></el-table>
        </el-tab-pane>
        <el-tab-pane label="返工后复检" name="recheck">
          <el-table :data="recheckRows" border><el-table-column prop="reworkNo" label="返工单号"/><el-table-column prop="orderNo" label="工单编号"/><el-table-column prop="productSn" label="产品SN"/><el-table-column prop="operatorName" label="返工操作员"/><el-table-column prop="defectDesc" label="原不合格原因" show-overflow-tooltip/><el-table-column label="返工完成时间"><template #default="s">{{ text(s.row.finishTime) }}</template></el-table-column><el-table-column label="操作" width="130"><template #default="s"><el-button size="small" type="warning" @click="openRecheck(s.row)">复检登记</el-button></template></el-table-column></el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    <QualityDialog v-model="dialogVisible" :task="current" :mode="dialogMode" @success="loadAll"/>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getPendingQuality } from '../../api/produce'
import { getPendingRecheck } from '../../api/quality'
import QualityDialog from './QualityDialog.vue'
import { asList, buildQueryParams, text } from '../../utils/format'
const rows = ref([]), recheckRows = ref([]), dialogVisible = ref(false), current = ref({}), dialogMode = ref('check'), activeTab = ref('initial')
const query = reactive({ queryField: 'all', keyword: '' })
async function loadInitial(){ rows.value = asList(await getPendingQuality(buildQueryParams(query))) }
async function loadRecheck(){ recheckRows.value = asList(await getPendingRecheck(buildQueryParams(query))) }
async function loadAll(){ await Promise.all([loadInitial(), loadRecheck()]) }
function resetQuery(){ query.queryField = 'all'; query.keyword = ''; loadAll() }
function openCheck(r){ current.value = r; dialogMode.value = 'check'; dialogVisible.value = true }
function openRecheck(r){ current.value = r; dialogMode.value = 'recheck'; dialogVisible.value = true }
onMounted(loadAll)
</script>
