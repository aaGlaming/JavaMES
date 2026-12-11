<script setup lang="ts">
import { ref } from "vue";
import { ElMessage } from "element-plus";
import ScheduleCard from "../components/ScheduleCard.vue";
import { createAgentSchedule, createRuleSchedule, type ScheduleView } from "../api";

const rulePlan = ref<ScheduleView | null>(null);
const agentPlan = ref<ScheduleView | null>(null);
const loading = ref(false);

async function run(kind: "rule" | "agent") {
  loading.value = true;
  try {
    if (kind === "rule") {
      rulePlan.value = await createRuleSchedule();
    } else {
      agentPlan.value = await createAgentSchedule();
    }
  } catch (cause) {
    ElMessage.error(cause instanceof Error ? cause.message : "排程失败");
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <el-space>
    <el-button type="primary" :loading="loading" @click="run('rule')">规则排程</el-button>
    <el-button type="success" :loading="loading" @click="run('agent')">询问 Agent</el-button>
  </el-space>
  <el-row :gutter="16" style="margin-top: 16px">
    <el-col :span="12">
      <ScheduleCard title="规则" :plan="rulePlan" />
    </el-col>
    <el-col :span="12">
      <ScheduleCard title="Agent" :plan="agentPlan" />
    </el-col>
  </el-row>
</template>
