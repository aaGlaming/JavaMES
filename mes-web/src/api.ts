export interface OrderView {
  id: number;
  code: string;
  processHours: number;
  dueHour: number;
  weight: number;
}

export interface MachineView {
  id: number;
  code: string;
  name: string;
}

export interface OperationView {
  orderId: number;
  machineId: number;
  orderCode: string;
  machineCode: string;
  startHour: number;
  endHour: number;
}

export interface ScheduleView {
  id: number;
  source: "RULE" | "AGENT";
  sequence: string[];
  weightedTardiness: number;
  makespanHours: number;
  operations: OperationView[];
  agentWeightedTardiness: number | null;
  scoreMismatch: boolean;
  degraded: boolean;
  rejectedReason: string | null;
  agentRunId: number | null;
}

export interface ToolCallView {
  callOrder: number;
  tool: string;
  arguments: string;
  summary: string;
}

export interface AgentRunView {
  id: number;
  planId: number;
  proposalSequence: string[];
  agentWeightedTardiness: number | null;
  degraded: boolean;
  trace: ToolCallView[];
}

export interface OpsStatus {
  java: string;
  pythonUp: boolean;
  mysqlUp: boolean;
  llmMode: string;
  scenario: string;
}

async function request<T>(path: string, method = "GET"): Promise<T> {
  const response = await fetch(path, { method });
  const body = await response.json();
  if (!response.ok) {
    throw new Error(body.rejectedReason ?? "请求失败");
  }
  return body as T;
}

export function getOrders() {
  return request<OrderView[]>("/api/orders");
}

export function getMachines() {
  return request<MachineView[]>("/api/machines");
}

export function createRuleSchedule() {
  return request<ScheduleView>("/api/schedules/rule", "POST");
}

export function createAgentSchedule() {
  return request<ScheduleView>("/api/agent/schedules", "POST");
}

export function getRun(id: string) {
  return request<AgentRunView>(`/api/agent-runs/${id}`);
}

export function getOpsStatus() {
  return request<OpsStatus>("/api/ops/status");
}
