<script setup lang="ts">
import type { ScheduleView } from "../api";

defineProps<{
  title: string;
  plan: ScheduleView | null;
}>();
</script>

<template>
  <el-card>
    <template #header>{{ title }}</template>
    <el-empty v-if="!plan" description="还没有结果" />
    <template v-else>
      <p>顺序 {{ plan.sequence.join(" → ") }}</p>
      <p>加权拖期 {{ plan.weightedTardiness }}，总完工 {{ plan.makespanHours }}</p>
      <p v-if="plan.scoreMismatch">Agent 自报 {{ plan.agentWeightedTardiness }}，已按 Java 分数保存</p>
      <p v-if="plan.degraded">Agent 已降级为规则排程</p>
      <el-table :data="plan.operations" size="small">
        <el-table-column prop="orderCode" label="工单" />
        <el-table-column prop="machineCode" label="机器" />
        <el-table-column prop="startHour" label="开始" />
        <el-table-column prop="endHour" label="结束" />
      </el-table>
      <router-link v-if="plan.agentRunId" :to="`/runs/${plan.agentRunId}`">查看轨迹</router-link>
    </template>
  </el-card>
</template>
