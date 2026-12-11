<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { getRun, type AgentRunView } from "../api";

const route = useRoute();
const run = ref<AgentRunView | null>(null);
const error = ref("");

async function load() {
  error.value = "";
  try {
    run.value = await getRun(String(route.params.id));
  } catch (cause) {
    run.value = null;
    error.value = cause instanceof Error ? cause.message : "加载失败";
  }
}

onMounted(load);
watch(() => route.params.id, load);
</script>

<template>
  <el-alert v-if="error" :title="error" type="error" />
  <template v-else-if="run">
    <p>提案 {{ run.proposalSequence.join(" → ") }}，Agent 自报 {{ run.agentWeightedTardiness }}</p>
    <el-table :data="run.trace">
      <el-table-column prop="callOrder" label="#" width="60" />
      <el-table-column prop="tool" label="工具" />
      <el-table-column prop="summary" label="结果" />
    </el-table>
  </template>
</template>
