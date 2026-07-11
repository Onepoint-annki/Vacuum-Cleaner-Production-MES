<template><div class="page"><div class="page-header"><div><h2 class="page-title">成品入库</h2><p class="page-desc">仓管员录入合格产品 SN、工单和库位，后端校验质检和重复入库</p></div><el-button type="primary" @click="load">刷新记录</el-button></div><div class="two-col"><el-card class="page-card" header="入库登记"><el-form ref="formRef" :model="form" :rules="rules" label-width="100px"><el-form-item label="产品SN" prop="productSn"><el-input v-model.trim="form.productSn" placeholder="SN202607100001"/></el-form-item><el-form-item label="工单" prop="workOrderId"><el-select v-model="form.workOrderId" filterable style="width:100%"><el-option v-for="o in orders" :key="o.id" :label="(o.orderNo||o.id)+' / '+(o.productModel||'-')" :value="o.id"/></el-select></el-form-item><el-form-item label="仓管员ID" prop="operatorId"><el-input-number v-model="form.operatorId" :min="1" style="width:100%"/></el-form-item><el-form-item label="库位" prop="locationCode"><el-input v-model.trim="form.locationCode" placeholder="A-01-01"/></el-form-item><el-button type="primary" :loading="saving" @click="submit">确认入库</el-button></el-form></el-card><el-card class="page-card" header="最近入库记录"><el-table v-loading="loading" :data="rows" border><el-table-column prop="productSn" label="产品SN" min-width="160"/><el-table-column prop="workOrderId" label="工单ID" width="100"/><el-table-column prop="locationCode" label="库位" min-width="100"><template #default="s">{{ text(s.row.locationCode) }}</template></el-table-column><el-table-column prop="inTime" label="入库时间" min-width="170"><template #default="s">{{ text(s.row.inTime) }}</template></el-table-column><template #empty><span class="table-empty">暂无数据，请先添加数据</span></template></el-table></el-card></div></div></template>
<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAuth } from '../../store/auth'
import { asList,text } from '../../utils/format'
import { getWorkOrderList } from '../../api/workOrder'
import { getStorageList,storageIn } from '../../api/storage'
const auth=getAuth(), loading=ref(false),saving=ref(false),formRef=ref(),rows=ref([]),orders=ref([])
const form=reactive({productSn:'',workOrderId:null,operatorId:auth.employeeId||null,locationCode:''})
const rules={productSn:[{required:true,message:'请输入产品SN',trigger:'blur'}],workOrderId:[{required:true,message:'请选择工单',trigger:'change'}],operatorId:[{required:true,message:'请输入仓管员ID',trigger:'blur'}],locationCode:[{required:true,message:'请输入库位',trigger:'blur'}]}
async function load(){loading.value=true;try{const [list,orderList]=await Promise.all([getStorageList(),getWorkOrderList()]);rows.value=asList(list);orders.value=asList(orderList)}finally{loading.value=false}}
async function submit(){await formRef.value.validate();saving.value=true;try{await storageIn({...form});ElMessage.success('入库成功');form.productSn='';form.locationCode='';load()}finally{saving.value=false}}
onMounted(load)
</script>
