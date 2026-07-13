<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">员工管理</h2>
        <p class="page-desc">新增员工时需要设置初始密码，列表、详情和编辑回显均不展示密码</p>
      </div>
      <el-button type="primary" @click="openAdd">新增员工</el-button>
    </div>

    <el-card class="page-card">
      <div class="toolbar">
        <el-select v-model="query.queryField" style="width:130px">
          <el-option label="全部" value="all" />
          <el-option label="工号" value="empNo" />
          <el-option label="姓名" value="empName" />
          <el-option label="部门" value="dept" />
          <el-option label="手机号" value="phone" />
        </el-select>
        <el-input v-model.trim="query.keyword" placeholder="请输入查询关键字" clearable style="width:240px" @keyup.enter="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="empNo" label="工号" />
        <el-table-column prop="empName" label="姓名">
          <template #default="s">{{ text(s.row.empName) }}</template>
        </el-table-column>
        <el-table-column prop="dept" label="部门">
          <template #default="s">{{ text(s.row.dept) }}</template>
        </el-table-column>
        <el-table-column label="角色">
          <template #default="s"><el-tag>{{ roleMap[s.row.role] || text(s.row.role) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号">
          <template #default="s">{{ text(s.row.phone) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="s"><el-tag :type="s.row.status === 1 ? 'success' : 'danger'">{{ statusMap[s.row.status] || text(s.row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="s">
            <el-button size="small" @click="showDetail(s.row)">详情</el-button>
            <el-button size="small" @click="openEdit(s.row)">编辑</el-button>
            <el-button size="small" :type="s.row.status === 1 ? 'warning' : 'success'" @click="changeStatus(s.row)">{{ s.row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button size="small" type="danger" @click="remove(s.row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty><span class="table-empty">暂无数据</span></template>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新增员工'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="工号" prop="empNo"><el-input v-model.trim="form.empNo" /></el-form-item>
        <el-form-item label="姓名" prop="empName"><el-input v-model.trim="form.empName" /></el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password"><el-input v-model="form.password" show-password /></el-form-item>
        <el-form-item label="角色" prop="role"><el-select v-model="form.role" style="width:100%"><el-option v-for="(name,id) in roleMap" :key="id" :label="name" :value="Number(id)" /></el-select></el-form-item>
        <el-form-item label="部门"><el-input v-model.trim="form.dept" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model.trim="form.phone" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template>
    </el-dialog>

    <DetailDialog v-model="detailVisible" title="员工详情" :rows="detailRows(current, 'employee')" />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addEmployee, deleteEmployee, getEmployeeList, updateEmployee, updateEmployeeStatus } from '../../api/employee'
import DetailDialog from '../../components/DetailDialog.vue'
import { asList, buildQueryParams, detailRows, roleMap, statusMap, text } from '../../utils/format'

const rows = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref()
const current = ref({})
const query = reactive({ queryField: 'all', keyword: '' })
const form = reactive({ id: null, empName: '', empNo: '', password: '', dept: '', role: 1, phone: '', status: 1 })
const passwordPattern = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/
const pwd = (_, v, cb) => {
  const value = String(v || '')
  if (isEdit.value && !value) return cb()
  if (!value) return cb(new Error('密码不能为空'))
  if (!passwordPattern.test(value)) return cb(new Error('密码必须 6~20 位，且必须同时包含字母和数字'))
  cb()
}
const rules = {
  empName: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  empNo: [{ required: true, message: '工号不能为空', trigger: 'blur' }],
  password: [{ validator: pwd, trigger: 'blur' }],
  role: [{ required: true, message: '角色不能为空', trigger: 'change' }]
}

function sanitizeEmployee(row) { const { password, ...rest } = row || {}; return rest }
function sanitizeEmployees(list) { return asList(list).map(sanitizeEmployee) }
async function load() { rows.value = sanitizeEmployees(await getEmployeeList(buildQueryParams(query))) }
function resetQuery() { query.queryField = 'all'; query.keyword = ''; load() }
function reset() { Object.assign(form, { id: null, empName: '', empNo: '', password: '', dept: '', role: 1, phone: '', status: 1 }) }
function openAdd() { reset(); isEdit.value = false; dialogVisible.value = true }
function openEdit(r) { reset(); Object.assign(form, sanitizeEmployee(r), { password: '' }); isEdit.value = true; dialogVisible.value = true }
function showDetail(r) { current.value = sanitizeEmployee(r); detailVisible.value = true }
async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    const payload = { ...form }
    if (isEdit.value && !payload.password) delete payload.password
    isEdit.value ? await updateEmployee(payload) : await addEmployee(payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}
async function changeStatus(r) { await updateEmployeeStatus(r.id, r.status === 1 ? 0 : 1); ElMessage.success('状态已更新'); load() }
async function remove(r) { await ElMessageBox.confirm('确认删除员工 ' + (r.empName || r.empNo) + ' 吗？', '删除确认', { type: 'warning' }); await deleteEmployee(r.id); ElMessage.success('删除成功'); load() }
onMounted(load)
</script>
