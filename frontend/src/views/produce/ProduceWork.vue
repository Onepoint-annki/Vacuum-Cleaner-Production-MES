<template>
  <div class="page">
    <div class="page-header"><div><h2 class="page-title">工序报工</h2><p class="page-desc">普通生产与返工任务统一在此报工；返工任务选择后自动带入原工单和产品SN</p></div><el-button @click="loadAll">刷新</el-button></div>
    <div class="two-col">
      <el-card header="开始生产">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
          <el-alert v-if="form.reworkTaskId" type="warning" show-icon :closable="false" :title="`当前为返工报工，返工单号：${selectedReworkNo}`" style="margin-bottom: 12px" />
          <el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn" :disabled="!!form.reworkTaskId" /></el-form-item>
          <el-form-item label="工单" prop="workOrderId"><el-select v-model="form.workOrderId" filterable style="width:100%" :disabled="!!form.reworkTaskId"><el-option v-for="o in orders" :key="o.id" :label="`${o.orderNo} / ${o.productModel} / ${workOrderStatusMap[o.status]}`" :value="o.id" /></el-select></el-form-item>
          <el-form-item label="工序" prop="processId"><el-select v-model="form.processId" filterable style="width:100%"><el-option v-for="p in processes" :key="p.id" :label="`${p.processCode} / ${p.processName}`" :value="p.id" /></el-select></el-form-item>
          <el-form-item label="工号" prop="employeeEmpNo"><el-input v-model.trim="form.employeeEmpNo" placeholder="请输入工号" :disabled="!!form.reworkTaskId" /></el-form-item>
          <el-form-item label="设备" prop="equipmentId"><el-select v-model="form.equipmentId" filterable style="width:100%"><el-option v-for="e in equipments" :key="e.id" :label="`${e.equipmentCode} / ${e.equipmentName}`" :value="e.id" /></el-select></el-form-item>
          <el-button type="primary" :loading="saving" @click="start">{{ form.reworkTaskId ? '开始返工报工' : '开始生产' }}</el-button>
          <el-button v-if="form.reworkTaskId" @click="clearRework">取消返工选择</el-button>
        </el-form>
      </el-card>
      <el-card header="未结束生产记录"><el-table :data="records" border><el-table-column prop="productSn" label="产品SN" /><el-table-column prop="orderNo" label="工单编号" /><el-table-column prop="processName" label="工序" /><el-table-column label="任务类型"><template #default="s">{{ isReworkRecord(s.row) ? '返工' : '生产' }}</template></el-table-column><el-table-column label="操作" width="120"><template #default="s"><el-button size="small" type="success" @click="finish(s.row)">结束生产</el-button></template></el-table-column></el-table></el-card>
    </div>

    <el-card class="page-card" header="我的返工生产任务">
      <el-table :data="reworkTasks" border>
        <el-table-column prop="reworkNo" label="返工单号" />
        <el-table-column prop="orderNo" label="原工单编号" />
        <el-table-column prop="productSn" label="产品SN" />
        <el-table-column prop="defectDesc" label="不合格原因" show-overflow-tooltip />
        <el-table-column prop="reworkDesc" label="返工要求" show-overflow-tooltip />
        <el-table-column label="状态"><template #default="s">{{ reworkStatusMap[s.row.status] || '未知' }}</template></el-table-column>
        <el-table-column label="操作" width="140"><template #default="s"><el-button size="small" type="primary" :disabled="s.row.status >= 3" @click="useReworkTask(s.row)">返工报工</el-button></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getWorkOrderList } from '../../api/workOrder'
import { getProcessList } from '../../api/process'
import { getEquipmentList } from '../../api/equipment'
import { finishProduce, getProduceRecords, startProduce } from '../../api/produce'
import { getReworkList } from '../../api/rework'
import { asList, workOrderStatusMap } from '../../utils/format'
import { getAuth } from '../../store/auth'
const auth = getAuth()
const orders = ref([]), processes = ref([]), equipments = ref([]), records = ref([]), reworkTasks = ref([]), saving = ref(false), formRef = ref()
const form = reactive({ productSn: '', workOrderId: null, processId: null, employeeEmpNo: auth.empNo || '', equipmentId: null, reworkTaskId: null })
const rules = { productSn: [{ required: true, message: '请输入产品SN', trigger: 'blur' }], workOrderId: [{ required: true, message: '请选择工单', trigger: 'change' }], processId: [{ required: true, message: '请选择工序', trigger: 'change' }], employeeEmpNo: [{ required: true, message: '请输入工号', trigger: 'blur' }], equipmentId: [{ required: true, message: '请选择设备', trigger: 'change' }] }
const reworkStatusMap = { 0: '待返工', 1: '已派工', 2: '返工中', 3: '已完成', 4: '已取消' }
const selectedReworkNo = computed(() => reworkTasks.value.find(t => t.id === form.reworkTaskId)?.reworkNo || '')
async function loadAll() {
  const [orderRes, processRes, equipmentRes, recordRes, reworkRes] = await Promise.all([
    getWorkOrderList({ pageSize: 200, queryField: 'all' }),
    getProcessList({ pageSize: 200, queryField: 'all' }),
    getEquipmentList({ pageSize: 200, queryField: 'all' }),
    getProduceRecords({ pageSize: 200, status: 0, queryField: 'all' }),
    getReworkList({ pageSize: 200, queryField: 'all' })
  ])
  orders.value = asList(orderRes).filter(o => o.status < 3)
  processes.value = asList(processRes).filter(p => p.status === 1)
  equipments.value = asList(equipmentRes).filter(e => e.status === 0)
  records.value = asList(recordRes)
  reworkTasks.value = asList(reworkRes).filter(t => t.status < 3)
}
function resetForm() { Object.assign(form, { productSn: '', workOrderId: null, processId: null, employeeEmpNo: auth.empNo || '', equipmentId: null, reworkTaskId: null }) }
function useReworkTask(task) {
  Object.assign(form, { productSn: task.productSn, workOrderId: task.workOrderId, employeeEmpNo: auth.empNo || '', reworkTaskId: task.id })
  ElMessage.info('已带入返工任务，请选择工序和设备后开始报工')
}
function clearRework() { resetForm() }
function isReworkRecord(row) { return row.remark && row.remark.startsWith('REWORK_TASK:') }
async function start() { await formRef.value.validate(); saving.value = true; try { await startProduce({ ...form }); ElMessage.success(form.reworkTaskId ? '返工报工已开始' : '开始生产成功'); resetForm(); loadAll() } finally { saving.value = false } }
async function finish(r) { await finishProduce({ recordId: r.id, remark: isReworkRecord(r) ? '返工报工完成' : '' }); ElMessage.success(isReworkRecord(r) ? '返工报工已完成' : '结束生产成功，产品已进入待检任务'); loadAll() }
onMounted(loadAll)
</script>
