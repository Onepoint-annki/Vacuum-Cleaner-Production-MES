<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">生产异常上报</h2>
      </div>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-card class="page-card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="form-inline">
        <el-form-item label="工单编号" prop="workOrderId">
          <el-select
            v-model="form.workOrderId"
            filterable
            clearable
            :loading="workOrderLoading"
            loading-text="正在加载工单..."
            no-data-text="暂无可上报异常的工单"
            no-match-text="未匹配到工单"
            placeholder="请选择工单编号"
            style="width: 240px"
            @change="handleWorkOrderChange"
            @clear="handleWorkOrderClear"
          >
            <el-option
              v-for="item in workOrderOptions"
              :key="item.id"
              :label="formatWorkOrderLabel(item)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="产品SN" prop="productSn">
          <el-select
            v-model="form.productSn"
            filterable
            clearable
            :disabled="!form.workOrderId"
            :loading="productSnLoading"
            loading-text="正在加载产品SN..."
            :no-data-text="form.workOrderId ? '当前工单暂无可选产品SN' : '请先选择工单编号'"
            no-match-text="未匹配到产品SN"
            placeholder="请选择产品SN"
            style="width: 240px"
          >
            <el-option v-for="sn in productSnOptions" :key="sn" :label="sn" :value="sn" />
          </el-select>
        </el-form-item>

        <el-form-item label="异常类型" prop="exceptionType">
          <el-input v-model.trim="form.exceptionType" placeholder="请输入异常类型，如设备故障" />
        </el-form-item>

        <el-form-item label="异常描述" prop="exceptionDesc">
          <el-input v-model.trim="form.exceptionDesc" type="textarea" placeholder="请描述异常现象、位置和影响" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submit">提交上报</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <div class="toolbar">
        <el-input v-model.trim="query.keyword" clearable placeholder="产品SN/工单/异常类型" style="width:260px" @keyup.enter="load" />
        <el-select v-model="query.status" clearable placeholder="状态" style="width:140px">
          <el-option label="待处理" :value="0" />
          <el-option label="处理中" :value="1" />
          <el-option label="已处理" :value="2" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
      </div>

      <el-table :data="rows" border empty-text="暂无异常上报记录">
        <el-table-column prop="productSn" label="产品SN" />
        <el-table-column prop="orderNo" label="工单编号" />
        <el-table-column prop="exceptionType" label="异常类型" />
        <el-table-column prop="exceptionDesc" label="异常描述" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="s"><el-tag :type="statusType(s.row.status)">{{ statusText(s.row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="handleResult" label="处理结果" show-overflow-tooltip />
        <el-table-column prop="reportTime" label="上报时间" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getProductionExceptionList,
  reportProductionException,
  getReportWorkOrders,
  getProductSnOptions
} from '../../api/productionException'
import { asList, buildQueryParams } from '../../utils/format'

const rows = ref([])
const formRef = ref(null)
const workOrderOptions = ref([])
const productSnOptions = ref([])
const workOrderLoading = ref(false)
const productSnLoading = ref(false)
const form = reactive({ productSn: '', workOrderId: null, exceptionType: '', exceptionDesc: '' })
const query = reactive({ keyword: '', status: null, queryField: 'all' })

const rules = {
  workOrderId: [{ required: true, message: '请选择工单编号', trigger: 'change' }],
  productSn: [{ required: true, message: '请选择产品SN', trigger: 'change' }],
  exceptionType: [{ required: true, message: '请输入异常类型', trigger: 'blur' }],
  exceptionDesc: [{ required: true, message: '请输入异常描述', trigger: 'blur' }]
}

const statusText = (v) => ({ 0: '待处理', 1: '处理中', 2: '已处理' }[Number(v)] || '未知')
const statusType = (v) => ({ 0: 'warning', 1: 'primary', 2: 'success' }[Number(v)] || 'info')
const workOrderStatusText = (v) => ({ 0: '未开工', 1: '生产中', 2: '已完工', 3: '已取消' }[Number(v)] || '未知')

function formatWorkOrderLabel(item) {
  const model = item.productModel ? ` / ${item.productModel}` : ''
  return `${item.orderNo}${model}（${workOrderStatusText(item.status)}）`
}

async function load() {
  rows.value = asList(await getProductionExceptionList({ ...buildQueryParams(query), status: query.status }))
}

async function loadWorkOrders() {
  workOrderLoading.value = true
  try {
    workOrderOptions.value = asList(await getReportWorkOrders())
  } finally {
    workOrderLoading.value = false
  }
}

async function loadProductSnOptions(workOrderId) {
  productSnOptions.value = []
  if (!workOrderId) return
  productSnLoading.value = true
  try {
    productSnOptions.value = asList(await getProductSnOptions(workOrderId))
  } finally {
    productSnLoading.value = false
  }
}

function handleWorkOrderChange(workOrderId) {
  form.productSn = ''
  formRef.value?.clearValidate?.('productSn')
  loadProductSnOptions(workOrderId)
}

function handleWorkOrderClear() {
  form.workOrderId = null
  form.productSn = ''
  productSnOptions.value = []
}

function reset() {
  Object.assign(form, { productSn: '', workOrderId: null, exceptionType: '', exceptionDesc: '' })
  productSnOptions.value = []
  formRef.value?.clearValidate?.()
}

async function submit() {
  await formRef.value?.validate()
  await reportProductionException({
    workOrderId: form.workOrderId,
    productSn: form.productSn,
    exceptionType: form.exceptionType,
    exceptionDesc: form.exceptionDesc
  })
  ElMessage.success('异常已上报')
  reset()
  load()
}

onMounted(() => {
  load()
  loadWorkOrders()
})
</script>