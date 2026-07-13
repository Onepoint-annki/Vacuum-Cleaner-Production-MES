<template>
  <el-dialog :model-value="modelValue" :title="title" width="720px" class="detail-dialog" @close="$emit('update:modelValue', false)">
    <el-descriptions v-if="rows.length" :column="2" border class="detail-descriptions">
      <el-descriptions-item v-for="item in rows" :key="item.label" :label="item.label">{{ item.value }}</el-descriptions-item>
    </el-descriptions>
    <el-empty v-else description="暂无详情数据" />
    <template #footer><el-button type="primary" @click="$emit('update:modelValue', false)">关闭</el-button></template>
  </el-dialog>
</template>
<script setup>
defineProps({ modelValue: Boolean, title: { type: String, default: '详情' }, rows: { type: Array, default: () => [] } })
defineEmits(['update:modelValue'])
</script>
<style scoped>
.detail-descriptions :deep(.el-descriptions__label) { width: 140px; color: #475569; font-weight: 650; background: #f8fafc; }
.detail-descriptions :deep(.el-descriptions__content) { color: #1f2937; word-break: break-word; }
@media (max-width: 768px) { .detail-descriptions :deep(.el-descriptions__body .el-descriptions__table) { font-size: 13px; } }
</style>
