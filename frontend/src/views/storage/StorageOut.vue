<template>
  <div class="page">
    <div class="page-header">
      <div><h2 class="page-title">产品出库</h2></div>
      <el-button @click="loadAll">刷新</el-button>
    </div>

    <el-card class="page-card">
      <el-form :model="form" label-width="100px" class="form-inline">
        <el-form-item label="库存记录" required>
          <el-select v-model="form.storageId" filterable clearable :loading="loadingOptions" placeholder="请选择可出库库存记录" style="width: 560px" @change="handleStorageChange" @clear="handleStorageChange(null)">
            <el-option v-for="item in storageOptions" :key="item.id" :label="storageOptionLabel(item)" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="产品SN"><el-input v-model="form.productSn" readonly placeholder="选择库存记录后自动填充" /></el-form-item>
        <el-form-item label="工单编号"><el-input v-model="form.orderNo" readonly placeholder="选择库存记录后自动填充" /></el-form-item>
        <el-form-item label="产品型号"><el-input v-model="form.productModel" readonly placeholder="选择库存记录后自动填充" /></el-form-item>
        <el-form-item label="备注"><el-input v-model.trim="form.remark" placeholder="出库原因/去向" /></el-form-item>
        <el-form-item><el-button type="primary" :loading="saving" @click="submit">确认出库</el-button></el-form-item>
      </el-form>

      <el-divider />
      <div class="toolbar">
        <el-input v-model.trim="query.keyword" clearable placeholder="产品SN/工单编号/产品型号/库位" style="width: 300px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
      <el-table :data="rows" border>
        <el-table-column prop="productSn" label="产品SN" />
        <el-table-column prop="orderNo" label="工单编号" />
        <el-table-column prop="productModel" label="产品型号" />
        <el-table-column prop="locationCode" label="库位" />
        <el-table-column prop="operatorName" label="操作员" />
        <el-table-column prop="outTime" label="出库时间" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableStorageOut, getStorageOutList, storageOut } from '../../api/storage'
import { asList, buildQueryParams } from '../../utils/format'

const rows = ref([])
const storageOptions = ref([])
const loadingOptions = ref(false)
const saving = ref(false)
const form = reactive({ storageId: null, productSn: '', orderNo: '', productModel: '', remark: '' })
const query = reactive({ keyword: '', queryField: 'all' })

function storageOptionLabel(item) {
  const storageNo = `库存记录：${item.id}`
  const model = item.productModel ? `型号：${item.productModel}` : '型号：无'
  const sn = item.productSn ? `SN：${item.productSn}` : 'SN：无'
  const orderNo = item.orderNo ? `工单：${item.orderNo}` : '工单：无'
  const location = item.locationCode ? `库位：${item.locationCode}` : '库位：无'
  return `${storageNo} / ${model} / ${sn} / ${orderNo} / ${location}`
}
function handleStorageChange(storageId) {
  const selected = storageOptions.value.find(item => item.id === storageId)
  form.productSn = selected?.productSn || ''
  form.orderNo = selected?.orderNo || ''
  form.productModel = selected?.productModel || ''
}
async function load() { rows.value = asList(await getStorageOutList(buildQueryParams(query))) }
async function loadOptions() {
  loadingOptions.value = true
  try {
    storageOptions.value = asList(await getAvailableStorageOut({ pageNum: 1, pageSize: 300 }))
    if (form.storageId && !storageOptions.value.some(item => item.id === form.storageId)) Object.assign(form, { storageId: null, productSn: '', orderNo: '', productModel: '' })
  } finally { loadingOptions.value = false }
}
async function loadAll() { await Promise.all([load(), loadOptions()]) }
async function submit() {
  if (!form.storageId) { ElMessage.warning('请选择库存记录'); return }
  const selected = storageOptions.value.find(item => item.id === form.storageId)
  if (!selected) { ElMessage.warning('所选库存记录不在可出库列表中，请刷新后重新选择'); return }
  Object.assign(form, { productSn: selected.productSn || '', orderNo: selected.orderNo || '', productModel: selected.productModel || '' })
  saving.value = true
  try {
    await storageOut({ storageId: form.storageId, productSn: form.productSn, remark: form.remark })
    ElMessage.success('出库成功')
    Object.assign(form, { storageId: null, productSn: '', orderNo: '', productModel: '', remark: '' })
    await loadAll()
  } finally { saving.value = false }
}

onMounted(loadAll)
</script>
