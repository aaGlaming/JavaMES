<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getOpsStatus, type OpsStatus } from "../api";

const status = ref<OpsStatus | null>(null);
const error = ref("");

onMounted(async () => {
  try {
    status.value = await getOpsStatus();
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : "加载失败";
  }
});
</script>

<template>
  <el-alert v-if="error" :title="error" type="error" />
  <el-descriptions v-else-if="status" :column="1" border>
    <el-descriptions-item label="Java">{{ status.java }}</el-descriptions-item>
    <el-descriptions-item label="Python">{{ status.pythonUp ? "在线" : "不可达" }}</el-descriptions-item>
    <el-descriptions-item label="MySQL">{{ status.mysqlUp ? "在线" : "不可达" }}</el-descriptions-item>
    <el-descriptions-item label="模型">{{ status.llmMode }}</el-descriptions-item>
    <el-descriptions-item label="场景">{{ status.scenario }}</el-descriptions-item>
  </el-descriptions>
</template>
