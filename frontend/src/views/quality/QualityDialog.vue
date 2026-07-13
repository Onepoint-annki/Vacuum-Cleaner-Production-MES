<template>
  <el-dialog :model-value="modelValue" title="质检登记" width="520px" @close="$emit('update:modelValue', false)">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn" placeholder="请输入产品SN"/></el-form-item>
      <el-form-item label="工单编号" prop="orderNo"><el-input v-model.trim="form.orderNo" placeholder="可为空，系统会按产品SN自动匹配"/></el-form-item>
      <el-form-item label="质检员工号" prop="inspectorEmpNo"><el-input v-model.trim="form.inspectorEmpNo" placeholder="请输入质检员工号"/></el-form-item>
      <el-form-item label="质检结果" prop="result"><el-radio-group v-model="form.result"><el-radio :value="1">合格</el-radio><el-radio :value="0">不合格</el-radio></el-radio-group></el-form-item>
      <el-form-item label="缺陷描述" prop="defectDesc"><el-input v-model.trim="form.defectDesc" type="textarea" placeholder="不合格时必须填写"/></el-form-item>
    </el-form>
    <template #footer><el-button @click="$emit('update:modelValue', false)">取消</el-button><el-button type="primary" :loading="saving" @click="submit">提交</el-button></template>
  </el-dialog>
</template>
<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { checkQuality } from '../../api/quality'
import { getAuth } from '../../store/auth'
const props = defineProps({ modelValue: Boolean, task: { type: Object, default: () => ({}) } })
const emit = defineEmits(['update:modelValue', 'success'])
const auth = getAuth(), formRef = ref(), saving = ref(false)
const form = reactive({ productSn: '', orderNo: '', inspectorEmpNo: auth.empNo || '', result: 1, defectDesc: '' })
const defectValidator = (_, v, cb) => form.result === 0 && !v ? cb(new Error('不合格时必须填写缺陷描述')) : cb()
const rules = { productSn: [{ required: true, message: '请输入产品SN', trigger: 'blur' }], inspectorEmpNo: [{ required: true, message: '请输入质检员工号', trigger: 'blur' }], defectDesc: [{ validator: defectValidator, trigger: 'blur' }] }
watch(() => props.modelValue, (v) => { if (v) Object.assign(form, { productSn: props.task?.productSn || '', orderNo: props.task?.orderNo || '', inspectorEmpNo: auth.empNo || '', result: 1, defectDesc: '' }) })
async function submit() { await formRef.value.validate(); saving.value = true; try { await checkQuality({ ...form }); ElMessage.success('质检登记成功'); emit('update:modelValue', false); emit('success') } finally { saving.value = false } }
</script>
