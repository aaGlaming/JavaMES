import { createRouter, createWebHistory } from "vue-router";
import OrdersView from "./views/OrdersView.vue";
import ScheduleView from "./views/ScheduleView.vue";
import TraceView from "./views/TraceView.vue";
import OpsView from "./views/OpsView.vue";

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", redirect: "/orders" },
    { path: "/orders", component: OrdersView },
    { path: "/schedule", component: ScheduleView },
    { path: "/runs/:id", component: TraceView },
    { path: "/ops", component: OpsView },
  ],
});
