<template>
  <el-dialog :model-value="modelValue" :title="title" width="640px" @close="$emit('update:modelValue', false)">
    <el-descriptions v-if="rows.length" :column="2" border>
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
