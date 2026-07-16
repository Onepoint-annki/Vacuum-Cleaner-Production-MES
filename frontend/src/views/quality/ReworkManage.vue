<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">返工管理</h2>
        <p class="page-desc">从不合格质检记录中选择工单，自动生成并派发返工任务</p>
      </div>
      <el-button @click="loadAll">刷新</el-button>
    </div>

    <el-card class="page-card" header="创建返工单">
      <el-form :model="form" label-width="120px" class="form-inline">
        <el-form-item label="不合格工单" required>
          <el-select v-model="form.qualityCheckId" filterable clearable placeholder="请选择不合格质检记录对应的工单" style="width: 760px">
            <el-option
              v-for="item in failedQualityRows"
              :key="item.id"
              :label="failedOptionLabel(item)"
              :value="item.id"
              :disabled="!!item.generatedReworkNo"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="返工说明">
          <el-input v-model.trim="form.reworkDesc" type="textarea" placeholder="可选；不填写时自动使用不合格原因生成返工要求" style="width: 420px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="create">生成返工单</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-alert type="info" show-icon :closable="false" title="多次返工时请重点核对检验类型、质检时间、关联返工单号和已生成返工单号，确认选择的是本次需要返工的不合格记录。" />
      <el-divider />
      <el-table :data="failedQualityRows" border>
        <el-table-column label="检验类型" width="110">
          <template #default="s">{{ checkTypeText(s.row.checkType) }}</template>
        </el-table-column>
        <el-table-column prop="checkTime" label="质检时间" width="170">
          <template #default="s">{{ displayValue(s.row.checkTime) }}</template>
        </el-table-column>
        <el-table-column prop="orderNo" label="工单编号" />
        <el-table-column prop="productSn" label="产品SN" />
        <el-table-column prop="reworkNo" label="关联返工单号" width="130">
          <template #default="s">{{ displayValue(s.row.reworkNo) }}</template>
        </el-table-column>
        <el-table-column prop="generatedReworkNo" label="已生成返工单号" width="140">
          <template #default="s">{{ displayValue(s.row.generatedReworkNo) }}</template>
        </el-table-column>
        <el-table-column prop="defectDesc" label="不合格原因" show-overflow-tooltip />
        <el-table-column prop="inspectorName" label="质检员" width="110" />
        <el-table-column label="操作" width="120">
          <template #default="s"><el-button size="small" type="primary" plain :disabled="!!s.row.generatedReworkNo" @click="selectFailed(s.row)">选择</el-button></template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card class="page-card" header="返工单列表">
      <div class="toolbar">
        <el-input v-model.trim="query.keyword" clearable placeholder="返工单号/产品SN/工单" style="width:260px" />
        <el-button type="primary" @click="loadReworks">查询</el-button>
      </div>
      <el-table :data="rows" border>
        <el-table-column prop="reworkNo" label="返工单号" />
        <el-table-column label="来源检验类型" width="120">
          <template #default="s">{{ checkTypeText(s.row.qualityCheckType) }}</template>
        </el-table-column>
        <el-table-column prop="qualityCheckTime" label="来源质检时间" width="170">
          <template #default="s">{{ displayValue(s.row.qualityCheckTime) }}</template>
        </el-table-column>
        <el-table-column prop="relatedReworkNo" label="来源关联返工单号" width="150">
          <template #default="s">{{ displayValue(s.row.relatedReworkNo) }}</template>
        </el-table-column>
        <el-table-column prop="orderNo" label="工单编号" />
        <el-table-column prop="productSn" label="产品SN" />
        <el-table-column prop="operatorName" label="操作员" />
        <el-table-column prop="reworkDesc" label="返工说明" show-overflow-tooltip />
        <el-table-column label="状态"><template #default="s">{{ statusMap[s.row.status] || '未知' }}</template></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="s">
            <el-dropdown @command="v => setStatus(s.row.id, v)">
              <el-button size="small">更新状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="(t, k) in statusMap" :key="k" :command="Number(k)">{{ t }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createRework, getReworkList, updateReworkStatus } from '../../api/rework'
import { getQualityList } from '../../api/quality'
import { asList, buildQueryParams } from '../../utils/format'

const statusMap = { 0: '待返工', 1: '已派工', 2: '返工中', 3: '已完成', 4: '已取消' }
const checkTypeMap = { 0: '生产初检', 1: '返工复检' }
const rows = ref([])
const failedQualityRows = ref([])
const form = reactive({ qualityCheckId: null, reworkDesc: '' })
const query = reactive({ keyword: '', queryField: 'all' })

function checkTypeText(value) {
  const key = Number(value || 0)
  return checkTypeMap[key] || '生产初检'
}
function displayValue(value) { return value || '无' }
function failedOptionLabel(item) {
  return `${checkTypeText(item.checkType)} / ${item.orderNo || '未关联工单'} / ${item.productSn || '无产品SN'} / 质检时间：${item.checkTime || '无'} / 关联返工单：${item.reworkNo || '无'} / 已生成返工：${item.generatedReworkNo || '无'} / ${item.defectDesc || '不合格'}`
}

async function loadReworks() { rows.value = asList(await getReworkList(buildQueryParams(query))) }
async function loadFailedQuality() { failedQualityRows.value = asList(await getQualityList({ pageSize: 200, result: 0, queryField: 'all' })) }
async function loadAll() { await Promise.all([loadReworks(), loadFailedQuality()]) }
function selectFailed(row) {
  if (row.generatedReworkNo) {
    ElMessage.warning(`该不合格记录已生成返工单：${row.generatedReworkNo}`)
    return
  }
  form.qualityCheckId = row.id
  const prefix = checkTypeText(row.checkType)
  if (!form.reworkDesc && row.defectDesc) form.reworkDesc = `${prefix}不合格返工：${row.defectDesc}`
}
function reset() { Object.assign(form, { qualityCheckId: null, reworkDesc: '' }) }
async function create() {
  if (!form.qualityCheckId) { ElMessage.warning('请先选择不合格工单'); return }
  await createRework({ qualityCheckId: form.qualityCheckId, reworkDesc: form.reworkDesc })
  ElMessage.success('返工单已生成并派发给对应操作工')
  reset()
  loadAll()
}
async function setStatus(id, status) { await updateReworkStatus(id, status); ElMessage.success('状态已更新'); loadReworks() }
onMounted(loadAll)
</script>
