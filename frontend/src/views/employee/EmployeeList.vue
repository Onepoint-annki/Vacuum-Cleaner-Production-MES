<template>
  <div class="page">
    <div class="page-header"><div><h2 class="page-title">员工管理</h2><p class="page-desc">员工账号列表查询、详情、新增、修改、删除和状态维护</p></div><el-button type="primary" @click="openAdd">新增员工</el-button></div>
    <el-card class="page-card"><el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="empNo" label="工号" min-width="110"/><el-table-column prop="empName" label="姓名" min-width="120"><template #default="s">{{ text(s.row.empName) }}</template></el-table-column><el-table-column prop="username" label="用户名" min-width="120"/><el-table-column prop="dept" label="部门" min-width="110"><template #default="s">{{ text(s.row.dept) }}</template></el-table-column><el-table-column label="角色" width="100"><template #default="s"><el-tag>{{ roleMap[s.row.role] || text(s.row.role) }}</el-tag></template></el-table-column><el-table-column prop="phone" label="手机号" min-width="130"><template #default="s">{{ text(s.row.phone) }}</template></el-table-column><el-table-column label="状态" width="90"><template #default="s"><el-tag :type="s.row.status===1?'success':'danger'">{{ statusMap[s.row.status] || text(s.row.status) }}</el-tag></template></el-table-column>
      <el-table-column label="操作" fixed="right" width="280"><template #default="s"><el-button size="small" @click="showDetail(s.row)">详情</el-button><el-button size="small" @click="openEdit(s.row)">编辑</el-button><el-button size="small" :type="s.row.status===1?'warning':'success'" @click="changeStatus(s.row)">{{ s.row.status===1?'禁用':'启用' }}</el-button><el-button size="small" type="danger" @click="remove(s.row)">删除</el-button></template></el-table-column>
      <template #empty><span class="table-empty">暂无数据，请先添加数据</span></template>
    </el-table></el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑员工':'新增员工'" width="560px"><el-form ref="formRef" :model="form" :rules="rules" label-width="90px"><el-form-item label="姓名" prop="empName"><el-input v-model.trim="form.empName"/></el-form-item><el-form-item label="工号" prop="empNo"><el-input v-model.trim="form.empNo" :disabled="isEdit"/></el-form-item><el-form-item label="用户名" prop="username"><el-input v-model.trim="form.username"/></el-form-item><el-form-item label="密码" prop="password"><el-input v-model="form.password" show-password :placeholder="isEdit?'留空表示不修改密码':'请输入密码'"/></el-form-item><el-form-item label="角色" prop="role"><el-select v-model="form.role" style="width:100%"><el-option v-for="(name,id) in roleMap" :key="id" :label="name" :value="Number(id)"/></el-select></el-form-item><el-form-item label="部门"><el-input v-model.trim="form.dept"/></el-form-item><el-form-item label="手机号"><el-input v-model.trim="form.phone"/></el-form-item><el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :value="1">启用</el-radio><el-radio :value="0">禁用</el-radio></el-radio-group></el-form-item></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template></el-dialog>
    <DetailDialog v-model="detailVisible" title="员工详情" :rows="detail" />
  </div>
</template>
<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEmployeeList, getEmployeeDetail, addEmployee, updateEmployee, deleteEmployee, updateEmployeeStatus } from '../../api/employee'
import { asList, roleMap, statusMap, text, detailRows } from '../../utils/format'
import DetailDialog from '../../components/DetailDialog.vue'
const loading=ref(false), saving=ref(false), dialogVisible=ref(false), detailVisible=ref(false), isEdit=ref(false), formRef=ref(), rows=ref([]), detail=ref([])
const form=reactive({id:null,empName:'',empNo:'',username:'',password:'',dept:'',role:1,phone:'',status:1})
const usernameValidator=(_,v,cb)=>/^[A-Za-z0-9_]{3,20}$/.test(v||'')?cb():cb(new Error('3到20位，只能包含字母、数字、下划线'))
const passwordValidator=(_,v,cb)=>isEdit.value&&!v?cb():(/^(?=.*[A-Za-z])(?=.*\d).{6,20}$/.test(v||'')?cb():cb(new Error('6到20位，必须同时包含字母和数字')))
const rules={empName:[{required:true,message:'请输入姓名',trigger:'blur'}],empNo:[{required:true,message:'请输入工号',trigger:'blur'}],username:[{required:true,validator:usernameValidator,trigger:'blur'}],password:[{validator:passwordValidator,trigger:'blur'}],role:[{required:true,message:'请选择角色',trigger:'change'}]}
async function load(){loading.value=true;try{rows.value=asList(await getEmployeeList())}finally{loading.value=false}}
function reset(){Object.assign(form,{id:null,empName:'',empNo:'',username:'',password:'',dept:'',role:1,phone:'',status:1})}
function openAdd(){reset();isEdit.value=false;dialogVisible.value=true} function openEdit(r){reset();Object.assign(form,r,{password:''});isEdit.value=true;dialogVisible.value=true}
async function submit(){await formRef.value.validate();saving.value=true;try{const data={...form};if(isEdit.value&&!data.password)delete data.password;isEdit.value?await updateEmployee(data):await addEmployee(data);ElMessage.success('保存成功');dialogVisible.value=false;load()}finally{saving.value=false}}
async function showDetail(r){detail.value=detailRows(await getEmployeeDetail(r.id));detailVisible.value=true}
async function changeStatus(r){const next=r.status===1?0:1;await ElMessageBox.confirm('确认'+(next===1?'启用':'禁用')+'该员工吗？','提示');await updateEmployeeStatus(r.id,next);ElMessage.success('操作成功');load()}
async function remove(r){await ElMessageBox.confirm('确认删除员工“'+(r.empName||r.username||r.id)+'”吗？删除后不可恢复。','危险操作',{type:'warning'});await deleteEmployee(r.id);ElMessage.success('删除成功');load()}
onMounted(load)
</script>
