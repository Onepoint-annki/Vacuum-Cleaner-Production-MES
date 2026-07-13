<template>
  <div class="page">
    <div class="page-header"><div><h2 class="page-title">工序报工</h2><p class="page-desc">选择工单、工序、工号和设备后开始生产，结束生产后自动进入待检任务</p></div><el-button @click="loadAll">刷新</el-button></div>
    <div class="two-col">
      <el-card header="开始生产">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn"/></el-form-item>
          <el-form-item label="工单" prop="workOrderId"><el-select v-model="form.workOrderId" filterable style="width:100%"><el-option v-for="o in orders" :key="o.id" :label="`${o.orderNo} / ${o.productModel} / ${workOrderStatusMap[o.status]}`" :value="o.id"/></el-select></el-form-item>
          <el-form-item label="工序" prop="processId"><el-select v-model="form.processId" filterable style="width:100%"><el-option v-for="p in processes" :key="p.id" :label="`${p.processCode} / ${p.processName}`" :value="p.id"/></el-select></el-form-item>
          <el-form-item label="工号" prop="employeeEmpNo"><el-input v-model.trim="form.employeeEmpNo" placeholder="请输入工号"/></el-form-item>
          <el-form-item label="设备" prop="equipmentId"><el-select v-model="form.equipmentId" filterable style="width:100%"><el-option v-for="e in equipments" :key="e.id" :label="`${e.equipmentCode} / ${e.equipmentName}`" :value="e.id"/></el-select></el-form-item>
          <el-button type="primary" :loading="saving" @click="start">开始生产</el-button>
        </el-form>
      </el-card>
      <el-card header="未结束生产记录"><el-table :data="records" border><el-table-column prop="productSn" label="产品SN"/><el-table-column prop="orderNo" label="工单编号"/><el-table-column prop="processName" label="工序"/><el-table-column label="操作" width="120"><template #default="s"><el-button size="small" type="success" @click="finish(s.row)">结束生产</el-button></template></el-table-column></el-table></el-card>
    </div>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getWorkOrderList } from '../../api/workOrder'
import { getProcessList } from '../../api/process'
import { getEquipmentList } from '../../api/equipment'
import { finishProduce, getProduceRecords, startProduce } from '../../api/produce'
import { asList, workOrderStatusMap } from '../../utils/format'
import { getAuth } from '../../store/auth'
const auth = getAuth()
const orders = ref([]), processes = ref([]), equipments = ref([]), records = ref([]), saving = ref(false), formRef = ref()
const form = reactive({ productSn: '', workOrderId: null, processId: null, employeeEmpNo: auth.empNo || '', equipmentId: null })
const rules = { productSn: [{ required: true, message: '请输入产品SN', trigger: 'blur' }], workOrderId: [{ required: true, message: '请选择工单', trigger: 'change' }], processId: [{ required: true, message: '请选择工序', trigger: 'change' }], employeeEmpNo: [{ required: true, message: '请输入工号', trigger: 'blur' }], equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }] }
async function loadAll() { orders.value = asList(await getWorkOrderList({ pageSize: 200, queryField: 'all' })).filter(o => o.status < 2); processes.value = asList(await getProcessList({ pageSize: 200, queryField: 'all' })).filter(p => p.status === 1); equipments.value = asList(await getEquipmentList({ pageSize: 200, queryField: 'all' })).filter(e => e.status === 0); records.value = asList(await getProduceRecords({ pageSize: 200, status: 0, queryField: 'all' })) }
async function start() { await formRef.value.validate(); saving.value = true; try { await startProduce({ ...form }); ElMessage.success('开始生产成功'); Object.assign(form, { productSn: '', workOrderId: null, processId: null, employeeEmpNo: auth.empNo || '', equipmentId: null }); loadAll() } finally { saving.value = false } }
async function finish(r) { await finishProduce({ recordId: r.id, remark: '' }); ElMessage.success('结束生产成功，产品已进入待检任务'); loadAll() }
onMounted(loadAll)
</script>
