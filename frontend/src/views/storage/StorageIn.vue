<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">成品入库</h2>
      </div>
      <el-button @click="loadProductOptions">刷新可入库产品</el-button>
    </div>

    <el-card class="page-card" style="max-width: 760px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
        <el-form-item label="产品SN" prop="productSn">
          <el-select
            v-model="form.productSn"
            filterable
            clearable
            :loading="loadingProducts"
            placeholder="请选择质检合格且未入库的产品SN"
            style="width: 100%"
            @change="handleProductChange"
            @clear="handleProductChange('')"
          >
            <el-option
              v-for="item in productOptions"
              :key="item.productSn"
              :label="productOptionLabel(item)"
              :value="item.productSn"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="工单编号">
          <el-input v-model="form.orderNo" readonly placeholder="选择产品SN后自动带出" />
        </el-form-item>
        <el-form-item label="产品型号">
          <el-input v-model="form.productModel" readonly placeholder="选择产品SN后自动带出" />
        </el-form-item>
        <el-form-item label="库位编码" prop="locationCode">
          <el-input v-model.trim="form.locationCode" placeholder="请输入库位编码" />
        </el-form-item>
        <el-form-item label="入库人员工号" prop="operatorEmpNo">
          <el-input v-model.trim="form.operatorEmpNo" placeholder="请输入入库人员工号" />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="submit">确认入库</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { storageIn, getPendingStorageIn } from '../../api/storage'
import { getAuth } from '../../store/auth'
import { asList } from '../../utils/format'

const auth = getAuth()
const formRef = ref()
const saving = ref(false)
const loadingProducts = ref(false)
const productOptions = ref([])
const form = reactive({ productSn: '', workOrderId: null, orderNo: '', productModel: '', locationCode: '', operatorEmpNo: auth.empNo || '' })
const rules = {
  productSn: [{ required: true, message: '请选择产品SN', trigger: 'change' }],
  locationCode: [{ required: true, message: '请输入库位编码', trigger: 'blur' }],
  operatorEmpNo: [{ required: true, message: '请输入入库人员工号', trigger: 'blur' }]
}

function productOptionLabel(item) {
  const sn = item.productSn || '无SN'
  const orderNo = item.orderNo || '无工单编号'
  const model = item.productModel || '无产品型号'
  return `${sn} / 工单：${orderNo} / 型号：${model}`
}

async function loadProductOptions() {
  loadingProducts.value = true
  try { productOptions.value = asList(await getPendingStorageIn({ pageNum: 1, pageSize: 200 })) }
  finally { loadingProducts.value = false }
}
function handleProductChange(productSn) {
  const selected = productOptions.value.find(item => item.productSn === productSn)
  form.workOrderId = selected?.workOrderId || null
  form.orderNo = selected?.orderNo || ''
  form.productModel = selected?.productModel || ''
}
async function submit() {
  if (!form.operatorEmpNo && auth.empNo) form.operatorEmpNo = auth.empNo
  await formRef.value.validate()
  saving.value = true
  try {
    await storageIn({ productSn: form.productSn, workOrderId: form.workOrderId, orderNo: form.orderNo, locationCode: form.locationCode, operatorEmpNo: form.operatorEmpNo })
    ElMessage.success('入库成功')
    Object.assign(form, { productSn: '', workOrderId: null, orderNo: '', productModel: '', locationCode: '', operatorEmpNo: auth.empNo || '' })
    await loadProductOptions()
  } finally { saving.value = false }
}

onMounted(loadProductOptions)
</script>
