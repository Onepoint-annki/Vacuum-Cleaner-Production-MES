<template>
  <div class="page">
    <div class="page-header">
      <div><h2 class="page-title">设备管理</h2><p class="page-desc">维护设备台账和运行状态</p></div>
      <el-button v-if="isAdmin" type="primary" @click="openAdd">新增设备</el-button>
    </div>
    <el-card class="page-card">
      <div class="toolbar">
        <el-select v-model="query.queryField" style="width:140px"><el-option label="全部" value="all"/><el-option label="设备编码" value="equipmentCode"/><el-option label="设备名称" value="equipmentName"/><el-option label="工位" value="workstation"/><el-option label="状态值" value="status"/></el-select>
        <el-input v-model.trim="query.keyword" placeholder="请输入关键字" clearable style="width:240px" @keyup.enter="load"/>
        <el-button type="primary" @click="load">查询</el-button><el-button @click="resetQuery">重置</el-button>
      </div>
      <el-table :data="rows" border stripe>
        <el-table-column prop="equipmentCode" label="设备编码"/>
        <el-table-column label="设备名称"><template #default="s">{{ text(s.row.equipmentName) }}</template></el-table-column>
        <el-table-column label="工位"><template #default="s">{{ text(s.row.workstation) }}</template></el-table-column>
        <el-table-column label="状态"><template #default="s"><el-tag class="status-tag" :type="equipmentStatusType(s.row.status)">{{ equipmentStatusMap[s.row.status] || text(s.row.status) }}</el-tag></template></el-table-column>
        <el-table-column label="上次维保"><template #default="s">{{ text(s.row.lastMaintainTime) }}</template></el-table-column>
        <el-table-column label="操作" width="330" fixed="right"><template #default="s"><div class="action-cell"><el-button size="small" @click="detail(s.row)">详情</el-button><template v-if="isAdmin"><el-button size="small" type="primary" @click="openEdit(s.row)">编辑</el-button><el-dropdown @command="st=>toggle(s.row,Number(st))"><el-button size="small" type="warning">切换状态</el-button><template #dropdown><el-dropdown-menu><el-dropdown-item v-for="(n,k) in equipmentStatusMap" :key="k" :command="k">{{ n }}</el-dropdown-item></el-dropdown-menu></template></el-dropdown><el-button size="small" type="danger" @click="remove(s.row)">删除</el-button></template></div></template></el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑设备':'新增设备'" width="560px"><el-form ref="formRef" :model="form" :rules="rules" label-width="100px"><el-form-item label="设备编码" prop="equipmentCode"><el-input v-model.trim="form.equipmentCode"/></el-form-item><el-form-item label="设备名称" prop="equipmentName"><el-input v-model.trim="form.equipmentName"/></el-form-item><el-form-item label="工位"><el-input v-model.trim="form.workstation"/></el-form-item><el-form-item label="状态"><el-select v-model="form.status" style="width:100%"><el-option v-for="(n,k) in equipmentStatusMap" :key="k" :label="n" :value="Number(k)"/></el-select></el-form-item><el-form-item label="上次维保"><el-date-picker v-model="form.lastMaintainTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择时间" style="width:100%"/></el-form-item><el-form-item label="备注"><el-input v-model.trim="form.remark" type="textarea"/></el-form-item></el-form><template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" :loading="saving" @click="submit">保存</el-button></template></el-dialog>
    <DetailDialog v-model="detailVisible" title="设备详情" :rows="detailRows(current,'equipment')"/>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref, computed } from 'vue'; import { useRoute } from 'vue-router'; import { ElMessage, ElMessageBox } from 'element-plus'; import { addEquipment, deleteEquipment, getEquipmentList, updateEquipment, updateEquipmentStatus } from '../../api/equipment'; import DetailDialog from '../../components/DetailDialog.vue'; import { asList, buildQueryParams, detailRows, equipmentStatusMap, equipmentStatusType, text } from '../../utils/format'; import { getRole } from '../../store/auth'
const route=useRoute(), isAdmin=computed(()=>getRole()===3), rows=ref([]), dialogVisible=ref(false), detailVisible=ref(false), isEdit=ref(false), saving=ref(false), formRef=ref(), current=ref({}); const query=reactive({queryField:'all',keyword:''}); const form=reactive({id:null,equipmentCode:'',equipmentName:'',workstation:'',status:0,lastMaintainTime:'',remark:''}); const rules={equipmentCode:[{required:true,message:'请输入设备编码',trigger:'blur'}],equipmentName:[{required:true,message:'请输入设备名称',trigger:'blur'}]}; async function load(){rows.value=asList(await getEquipmentList(buildQueryParams(query)))} function applyRouteQuery(){if(route.query.status!==undefined){query.queryField='status';query.keyword=String(route.query.status)}} function resetQuery(){query.queryField='all';query.keyword='';load()} function reset(){Object.assign(form,{id:null,equipmentCode:'',equipmentName:'',workstation:'',status:0,lastMaintainTime:'',remark:''})} function openAdd(){reset();isEdit.value=false;dialogVisible.value=true} function openEdit(r){reset();Object.assign(form,r);isEdit.value=true;dialogVisible.value=true} function detail(r){current.value=r;detailVisible.value=true} async function submit(){await formRef.value.validate();saving.value=true;try{isEdit.value?await updateEquipment({...form}):await addEquipment({...form});ElMessage.success('保存成功');dialogVisible.value=false;load()}finally{saving.value=false}} async function toggle(r,st){await updateEquipmentStatus(r.id,st);ElMessage.success('状态已更新');load()} async function remove(r){await ElMessageBox.confirm(`确认删除设备“${r.equipmentName||r.equipmentCode}”吗？`,'危险操作',{type:'warning'});await deleteEquipment(r.id);ElMessage.success('删除成功');load()} onMounted(()=>{applyRouteQuery();load()})
</script>
