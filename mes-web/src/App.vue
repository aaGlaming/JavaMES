<script setup lang="ts">
import { computed } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();
const active = computed(() => (route.path.startsWith("/runs") ? "/schedule" : route.path));
</script>

<template>
  <el-container>
    <el-header>
      <el-menu mode="horizontal" router :key="active" :default-active="active">
        <el-menu-item index="/orders">工单</el-menu-item>
        <el-menu-item index="/schedule">排程</el-menu-item>
        <el-menu-item index="/ops">状态</el-menu-item>
      </el-menu>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>
