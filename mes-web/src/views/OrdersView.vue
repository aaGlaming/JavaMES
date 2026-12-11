<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getMachines, getOrders, type MachineView, type OrderView } from "../api";

const orders = ref<OrderView[]>([]);
const machines = ref<MachineView[]>([]);
const error = ref("");

onMounted(async () => {
  try {
    orders.value = await getOrders();
    machines.value = await getMachines();
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : "加载失败";
  }
});
</script>

<template>
  <el-alert v-if="error" :title="error" type="error" />
  <el-row :gutter="16">
    <el-col :span="14">
      <el-table :data="orders">
        <el-table-column prop="code" label="工单" />
        <el-table-column prop="processHours" label="加工小时" />
        <el-table-column prop="dueHour" label="交期小时" />
        <el-table-column prop="weight" label="权重" />
      </el-table>
    </el-col>
    <el-col :span="10">
      <el-table :data="machines">
        <el-table-column prop="code" label="机器" />
        <el-table-column prop="name" label="名称" />
      </el-table>
    </el-col>
  </el-row>
</template>
