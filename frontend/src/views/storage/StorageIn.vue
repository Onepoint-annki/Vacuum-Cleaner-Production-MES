<template>
  <div class="page"><div class="page-header"><div><h2 class="page-title">成品入库</h2><p class="page-desc">只有质检合格产品可以入库</p></div></div><el-card class="page-card" style="max-width:640px"><el-form ref="formRef" :model="form" :rules="rules" label-width="120px"><el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn" placeholder="请输入产品SN"/></el-form-item><el-form-item label="工单编号"><el-input v-model.trim="form.orderNo" placeholder="可为空，系统会按质检记录自动匹配"/></el-form-item><el-form-item label="库位编码" prop="locationCode"><el-input v-model.trim="form.locationCode" placeholder="请输入库位编码"/></el-form-item><el-form-item label="入库人员工号" prop="operatorEmpNo"><el-input v-model.trim="form.operatorEmpNo" placeholder="请输入入库人员工号"/></el-form-item><el-button type="primary" :loading="saving" @click="submit">确认入库</el-button></el-form></el-card></div>
</template>
<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { storageIn } from '../../api/storage'
import { getAuth } from '../../store/auth'
const auth = getAuth(), formRef = ref(), saving = ref(false)
const form = reactive({ productSn: '', orderNo: '', locationCode: '', operatorEmpNo: auth.empNo || '' })
const rules = { productSn: [{ required: true, message: '请输入产品SN', trigger: 'blur' }], locationCode: [{ required: true, message: '请输入库位编码', trigger: 'blur' }], operatorEmpNo: [{ required: true, message: '请输入入库人员工号', trigger: 'blur' }] }
async function submit() { await formRef.value.validate(); saving.value = true; try { await storageIn({ ...form }); ElMessage.success('入库成功'); Object.assign(form, { productSn: '', orderNo: '', locationCode: '', operatorEmpNo: auth.empNo || '' }) } finally { saving.value = false } }
</script>
