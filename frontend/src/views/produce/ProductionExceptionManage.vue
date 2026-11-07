<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">生产异常管理</h2>
      </div>
      <el-button @click="load">刷新</el-button>
    </div>
    <el-card class="page-card">
      <div class="toolbar">
        <el-select v-model="query.queryField" style="width: 150px">
          <el-option label="全部" value="all" />
          <el-option label="产品SN" value="productSn" />
          <el-option label="工单编号" value="orderNo" />
          <el-option label="异常类型" value="exceptionType" />
          <el-option label="异常描述" value="exceptionDesc" />
        </el-select>
        <el-input v-model.trim="query.keyword" clearable placeholder="请输入产品SN、工单编号或异常内容" style="width: 300px" @keyup.enter="load" />
        <el-select v-model="query.status" clearable placeholder="处理状态" style="width: 140px">
          <el-option label="待处理" :value="0" />
          <el-option label="处理中" :value="1" />
          <el-option label="已处理" :value="2" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无生产异常记录">
        <el-table-column prop="productSn" label="产品SN" min-width="150"><template #default="s">{{ display(s.row.productSn) }}</template></el-table-column>
        <el-table-column prop="orderNo" label="工单编号" min-width="140"><template #default="s">{{ display(s.row.orderNo) }}</template></el-table-column>
        <el-table-column prop="exceptionType" label="异常类型" min-width="130"><template #default="s">{{ display(s.row.exceptionType) }}</template></el-table-column>
        <el-table-column prop="exceptionDesc" label="异常描述" min-width="220" show-overflow-tooltip><template #default="s">{{ display(s.row.exceptionDesc || s.row.description) }}</template></el-table-column>
        <el-table-column prop="reporterName" label="上报人" width="110"><template #default="s">{{ display(s.row.reporterName || s.row.reportUserName) }}</template></el-table-column>
        <el-table-column label="处理状态" width="110"><template #default="s"><el-tag :type="statusType(s.row.status)">{{ statusText(s.row.status) }}</el-tag></template></el-table-column>
        <el-table-column prop="handleResult" label="处理结果" min-width="180" show-overflow-tooltip><template #default="s">{{ display(s.row.handleResult) }}</template></el-table-column>
        <el-table-column prop="handlerName" label="处理人" width="110"><template #default="s">{{ display(s.row.handlerName) }}</template></el-table-column>
        <el-table-column prop="reportTime" label="上报时间" width="170"><template #default="s">{{ display(s.row.reportTime) }}</template></el-table-column>
        <el-table-column label="操作" width="310" fixed="right"><template #default="s"><div class="action-cell">
          <el-button size="small" @click="openDetail(s.row)">详情</el-button>
          <el-button size="small" type="primary" @click="openEdit(s.row)">编辑</el-button>
          <el-button v-if="Number(s.row.status || 0) === 0" size="small" type="warning" @click="startHandle(s.row)">开始处理</el-button>
          <el-button v-else-if="Number(s.row.status) === 1" size="small" type="success" @click="openFinish(s.row)">完成处理</el-button>
          <el-tag v-else size="small" type="success" effect="plain">已处理</el-tag>
          <el-button size="small" type="danger" @click="remove(s.row)">删除</el-button>
        </div></template></el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="detailVisible" title="异常详情" width="680px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="产品SN">{{ display(current.productSn) }}</el-descriptions-item>
        <el-descriptions-item label="工单编号">{{ display(current.orderNo) }}</el-descriptions-item>
        <el-descriptions-item label="异常类型">{{ display(current.exceptionType) }}</el-descriptions-item>
        <el-descriptions-item label="处理状态"><el-tag :type="statusType(current.status)">{{ statusText(current.status) }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="上报人">{{ display(current.reporterName || current.reportUserName) }}</el-descriptions-item>
        <el-descriptions-item label="上报时间">{{ display(current.reportTime) }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ display(current.handlerName) }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ display(current.handleTime) }}</el-descriptions-item>
        <el-descriptions-item label="异常描述" :span="2">{{ display(current.exceptionDesc || current.description) }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ display(current.handleResult) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer><el-button @click="detailVisible = false">关闭</el-button></template>
    </el-dialog>
    <el-dialog v-model="editVisible" title="编辑异常信息" width="560px" @closed="editFormRef?.clearValidate?.()">
      <el-alert title="这里只能修改异常基础信息，处理状态请通过“开始处理/完成处理”按流程流转。" type="info" show-icon :closable="false" class="dialog-alert" />
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="92px">
        <el-form-item label="工单ID" prop="workOrderId"><el-input v-model="editForm.workOrderId" placeholder="请输入工单ID，可为空" clearable /></el-form-item>
        <el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="editForm.productSn" placeholder="请输入产品SN" clearable /></el-form-item>
        <el-form-item label="异常类型" prop="exceptionType"><el-input v-model.trim="editForm.exceptionType" placeholder="请输入异常类型，如设备故障" /></el-form-item>
        <el-form-item label="异常描述" prop="exceptionDesc"><el-input v-model.trim="editForm.exceptionDesc" type="textarea" :rows="4" placeholder="请描述异常现象、位置和影响" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="editVisible = false">取消</el-button><el-button type="primary" :loading="saving" @click="submitEdit">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="finishVisible" title="完成异常处理" width="520px" @closed="finishFormRef?.clearValidate?.()">
      <el-form ref="finishFormRef" :model="finishForm" :rules="finishRules" label-width="92px">
        <el-form-item label="处理结果" prop="handleResult"><el-input v-model.trim="finishForm.handleResult" type="textarea" :rows="5" maxlength="500" show-word-limit placeholder="请填写处理结果、原因分析或后续措施" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="finishVisible = false">取消</el-button><el-button type="success" :loading="saving" @click="submitFinish">确认完成</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteProductionException, getProductionExceptionDetail, getProductionExceptionList, handleProductionException, updateProductionException } from '../../api/productionException'
import { asList, buildQueryParams } from '../../utils/format'
const rows = ref([]), loading = ref(false), saving = ref(false), detailVisible = ref(false), editVisible = ref(false), finishVisible = ref(false)
const current = ref({}), editFormRef = ref(null), finishFormRef = ref(null)
const query = reactive({ queryField: 'all', keyword: '', status: null })
const editForm = reactive({ id: null, workOrderId: '', productSn: '', exceptionType: '', exceptionDesc: '' })
const finishForm = reactive({ id: null, handleResult: '' })
const editRules = { exceptionType: [{ required: true, message: '请输入异常类型', trigger: 'blur' }], exceptionDesc: [{ required: true, message: '请输入异常描述', trigger: 'blur' }] }
const finishRules = { handleResult: [{ required: true, message: '请填写处理结果', trigger: 'blur' }] }
const statusText = (v) => ({ 0: '待处理', 1: '处理中', 2: '已处理' }[Number(v)] || '未知')
const statusType = (v) => ({ 0: 'warning', 1: 'primary', 2: 'success' }[Number(v)] || 'info')
const display = (v) => (v === null || v === undefined || v === '' ? '无' : v)
const normalizeId = (v) => { if (v === '' || v === null || v === undefined) return null; const n = Number(v); return Number.isFinite(n) ? Math.trunc(n) : v }
async function load() { loading.value = true; try { rows.value = asList(await getProductionExceptionList({ ...buildQueryParams(query), status: query.status })) } finally { loading.value = false } }
function resetQuery() { Object.assign(query, { queryField: 'all', keyword: '', status: null }); load() }
async function fetchDetail(row) { return await getProductionExceptionDetail(row.id) }
async function openDetail(row) { current.value = await fetchDetail(row); detailVisible.value = true }
async function openEdit(row) { const d = await fetchDetail(row); Object.assign(editForm, { id: d.id, workOrderId: d.workOrderId ?? '', productSn: d.productSn || '', exceptionType: d.exceptionType || '', exceptionDesc: d.exceptionDesc || d.description || '' }); editVisible.value = true }
async function submitEdit() { await editFormRef.value?.validate(); saving.value = true; try { await updateProductionException({ id: editForm.id, workOrderId: normalizeId(editForm.workOrderId), productSn: editForm.productSn, exceptionType: editForm.exceptionType, exceptionDesc: editForm.exceptionDesc }); ElMessage.success('异常信息已更新'); editVisible.value = false; load() } finally { saving.value = false } }
async function startHandle(row) { await ElMessageBox.confirm('确认将该异常状态流转为“处理中”吗？', '开始处理', { type: 'warning' }); await handleProductionException({ id: row.id, status: 1, handleResult: '' }); ElMessage.success('异常已进入处理中'); load() }
function openFinish(row) { Object.assign(finishForm, { id: row.id, handleResult: row.handleResult || '' }); finishVisible.value = true }
async function submitFinish() { await finishFormRef.value?.validate(); saving.value = true; try { await handleProductionException({ id: finishForm.id, status: 2, handleResult: finishForm.handleResult }); ElMessage.success('异常已处理完成'); finishVisible.value = false; load() } finally { saving.value = false } }
async function remove(row) { await ElMessageBox.confirm('确认删除异常记录“' + (row.productSn || row.orderNo || row.id) + '”吗？删除后不可恢复。', '删除确认', { type: 'warning' }); await deleteProductionException(row.id); ElMessage.success('异常记录已删除'); load() }
onMounted(load)
</script>
<style scoped>
.dialog-alert { margin-bottom: 14px; }
.action-cell { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
</style>
