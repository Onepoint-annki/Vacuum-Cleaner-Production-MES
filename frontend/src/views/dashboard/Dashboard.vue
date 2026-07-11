<template>
  <div class="page">
    <div class="page-header">
      <div><h2 class="page-title">数据看板</h2><p class="page-desc">展示工单数量、今日产量、设备状态、库存预警等汇总信息</p></div>
      <el-button type="primary" :loading="loading" @click="load">刷新</el-button>
    </div>
    <div v-loading="loading" class="stat-grid">
      <div v-for="item in items" :key="item.key" class="stat-card">
        <div class="stat-label">{{ item.key }}</div>
        <div class="stat-value">{{ text(item.value) }}</div>
      </div>
      <el-empty v-if="!loading && items.length === 0" description="暂无数据，请先添加数据" />
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { getDashboardSummary } from '../../api/dashboard'
import { flatEntries, text } from '../../utils/format'
const loading = ref(false)
const items = ref([])
async function load() {
  loading.value = true
  try { items.value = flatEntries(await getDashboardSummary()) } finally { loading.value = false }
}
onMounted(load)
</script>
