<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2 class="page-title">{{ isAdmin ? '质检记录' : '质检登记/记录' }}</h2>
        <p class="page-desc">{{ isAdmin ? '查看、查询和筛选质检历史记录' : '查询质检历史，也可手工登记已完成生产的产品' }}</p>
      </div>
      <el-button v-if="isQuality" type="primary" @click="openAdd">新增质检登记</el-button>
    </div>
    <el-card class="page-card">
      <div class="toolbar">
        <el-select v-model="query.queryField" style="width:140px">
          <el-option label="全部" value="all"/><el-option label="产品SN" value="productSn"/><el-option label="工单编号" value="orderNo"/><el-option label="质检员" value="inspectorName"/><el-option label="结果值" value="result"/>
        </el-select>
        <el-input v-model.trim="query.keyword" placeholder="请输入关键字" clearable style="width:240px" @keyup.enter="load"/>
        <el-select v-model="result" clearable placeholder="结果" style="width:120px"><el-option label="合格" :value="1"/><el-option label="不合格" :value="0"/></el-select>
        <el-button type="primary" @click="load">查询</el-button><el-button @click="resetQuery">重置</el-button>
      </div>
      <el-table :data="rows" border>
        <el-table-column prop="productSn" label="产品SN"/><el-table-column prop="orderNo" label="工单编号"/><el-table-column label="检验类型"><template #default="s">{{ s.row.checkType === 1 ? '返工复检' : '生产初检' }}</template></el-table-column><el-table-column prop="reworkNo" label="关联返工单号"/><el-table-column prop="inspectorName" label="质检员"/>
        <el-table-column label="结果"><template #default="s"><el-tag :type="s.row.result===1?'success':'danger'">{{ qualityResultMap[s.row.result] || text(s.row.result) }}</el-tag></template></el-table-column>
        <el-table-column label="缺陷描述"><template #default="s">{{ text(s.row.defectDesc) }}</template></el-table-column><el-table-column label="质检时间"><template #default="s">{{ text(s.row.checkTime) }}</template></el-table-column>
        <el-table-column label="操作" width="90"><template #default="s"><el-button size="small" @click="detail(s.row)">详情</el-button></template></el-table-column>
      </el-table>
    </el-card>
    <QualityDialog v-if="isQuality" v-model="dialogVisible" @success="load"/><DetailDialog v-model="detailVisible" title="质检详情" :rows="detailRows(current,'quality')"/>
  </div>
</template>
<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getQualityList } from '../../api/quality'
import QualityDialog from './QualityDialog.vue'
import DetailDialog from '../../components/DetailDialog.vue'
import { asList, buildQueryParams, detailRows, qualityResultMap, text } from '../../utils/format'
import { getRole } from '../../store/auth'
const rows = ref([]), dialogVisible = ref(false), detailVisible = ref(false), current = ref({}), result = ref('')
const query = reactive({ queryField: 'all', keyword: '' })
const isQuality = computed(() => getRole() === 2)
const isAdmin = computed(() => getRole() === 3)
async function load() { const p = buildQueryParams(query); if (result.value !== '' && result.value !== null) p.result = result.value; rows.value = asList(await getQualityList(p)) }
function resetQuery() { query.queryField = 'all'; query.keyword = ''; result.value = ''; load() }
function openAdd() { if (!isQuality.value) return; current.value = {}; dialogVisible.value = true }
function detail(r) { current.value = r; detailVisible.value = true }
onMounted(load)
</script>
