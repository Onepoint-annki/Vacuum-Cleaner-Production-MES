<template><div class="page"><div class="page-header"><div><h2 class="page-title">入库汇总</h2><p class="page-desc">动态展示后端返回的入库统计数据</p></div><el-button type="primary" :loading="loading" @click="load">刷新</el-button></div><div v-loading="loading" class="stat-grid"><div v-for="item in items" :key="item.key" class="stat-card"><div class="stat-label">{{ item.key }}</div><div class="stat-value">{{ text(item.value) }}</div></div><el-empty v-if="!loading && items.length===0" description="暂无数据，请先添加数据" /></div></div></template>
<script setup>
import { ref,onMounted } from 'vue'
import { getStorageSummary } from '../../api/storage'
import { flatEntries,text } from '../../utils/format'
const loading=ref(false),items=ref([])
async function load(){loading.value=true;try{items.value=flatEntries(await getStorageSummary())}finally{loading.value=false}}
onMounted(load)
</script>
