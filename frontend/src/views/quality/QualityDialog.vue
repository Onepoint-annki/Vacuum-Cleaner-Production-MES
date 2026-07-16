<template>
  <el-dialog :model-value="modelValue" :title="dialogTitle" width="520px" @close="$emit('update:modelValue', false)">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-alert v-if="mode === 'recheck'" type="warning" show-icon :closable="false" :title="`返工后复检：返工单号 ${task?.reworkNo || ''}`" style="margin-bottom: 12px" />
      <el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn" placeholder="请输入产品SN" :disabled="mode === 'recheck'" /></el-form-item>
      <el-form-item label="工单编号" prop="orderNo"><el-input v-model.trim="form.orderNo" placeholder="可为空，系统会按产品SN自动匹配" :disabled="mode === 'recheck'" /></el-form-item>
      <el-form-item label="质检员工号" prop="inspectorEmpNo"><el-input v-model.trim="form.inspectorEmpNo" placeholder="请输入质检员工号" /></el-form-item>
      <el-form-item :label="mode === 'recheck' ? '复检结果' : '质检结果'" prop="result"><el-radio-group v-model="form.result"><el-radio :value="1">合格</el-radio><el-radio :value="0">不合格</el-radio></el-radio-group></el-form-item>
      <el-form-item label="缺陷描述" prop="defectDesc"><el-input v-model.trim="form.defectDesc" type="textarea" placeholder="不合格时必须填写" /></el-form-item>
    </el-form>
    <template #footer><el-button @click="$emit('update:modelValue', false)">取消</el-button><el-button type="primary" :loading="saving" @click="submit">提交</el-button></template>
  </el-dialog>
</template>
<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { checkQuality, recheckQuality } from '../../api/quality'
import { getAuth } from '../../store/auth'
const props = defineProps({ modelValue: Boolean, task: { type: Object, default: () => ({}) }, mode: { type: String, default: 'check' } })
const emit = defineEmits(['update:modelValue', 'success'])
const auth = getAuth(), formRef = ref(), saving = ref(false)
const dialogTitle = computed(() => props.mode === 'recheck' ? '返工后复检' : '质检登记')
const form = reactive({ productSn: '', orderNo: '', inspectorEmpNo: auth.empNo || '', result: 1, defectDesc: '', reworkTaskId: null, originalCheckId: null })
const defectValidator = (_, v, cb) => form.result === 0 && !v ? cb(new Error('不合格时必须填写缺陷描述')) : cb()
const rules = { productSn: [{ required: true, message: '请输入产品SN', trigger: 'blur' }], inspectorEmpNo: [{ required: true, message: '请输入质检员工号', trigger: 'blur' }], defectDesc: [{ validator: defectValidator, trigger: 'blur' }] }
watch(() => props.modelValue, (v) => {
  if (v) Object.assign(form, {
    productSn: props.task?.productSn || '',
    orderNo: props.task?.orderNo || '',
    inspectorEmpNo: auth.empNo || '',
    result: 1,
    defectDesc: '',
    reworkTaskId: props.mode === 'recheck' ? props.task?.id : null,
    originalCheckId: props.mode === 'recheck' ? props.task?.qualityCheckId : null
  })
})
async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (props.mode === 'recheck') await recheckQuality({ ...form, checkType: 1 })
    else await checkQuality({ ...form, checkType: 0 })
    ElMessage.success(props.mode === 'recheck' ? '复检登记成功' : '质检登记成功')
    emit('update:modelValue', false)
    emit('success')
  } finally { saving.value = false }
}
</script>
