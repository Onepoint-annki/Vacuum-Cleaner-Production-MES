<template>
  <el-dialog :model-value="modelValue" :title="title" width="680px" @close="$emit('update:modelValue', false)">
    <el-descriptions v-if="rows.length" :column="2" border>
      <el-descriptions-item v-for="item in rows" :key="item.label" :label="item.label">{{ item.value }}</el-descriptions-item>
    </el-descriptions>
    <el-empty v-else description="??????" />
    <template #footer><el-button type="primary" @click="$emit('update:modelValue', false)">??</el-button></template>
  </el-dialog>
</template>
<script setup>
defineProps({ modelValue: Boolean, title: { type: String, default: '??' }, rows: { type: Array, default: () => [] } })
defineEmits(['update:modelValue'])
</script>
