package com.javaagent.mes.api;

import java.math.BigDecimal;
import java.util.List;

public final class ApiModels {

    private ApiModels() {
    }

    public record OrderView(Long id, String code, BigDecimal processHours, BigDecimal dueHour, Integer weight) {
    }

    public record MachineView(Long id, String code, String name) {
    }

    public record OperationView(
            Long orderId,
            Long machineId,
            String orderCode,
            String machineCode,
            BigDecimal startHour,
            BigDecimal endHour) {
    }

    public record ScheduleView(
            Long id,
            String source,
            List<String> sequence,
            BigDecimal weightedTardiness,
            BigDecimal makespanHours,
            List<OperationView> operations,
            BigDecimal agentWeightedTardiness,
            boolean scoreMismatch,
            boolean degraded,
            String rejectedReason,
            Long agentRunId) {
    }

    public record ToolCallView(Integer callOrder, String tool, String arguments, String summary) {
    }

    public record AgentRunView(
            Long id,
            Long planId,
            List<String> proposalSequence,
            BigDecimal agentWeightedTardiness,
            boolean degraded,
            List<ToolCallView> trace) {
    }

    public record OpsStatus(String java, boolean pythonUp, boolean mysqlUp, String llmMode, String scenario) {
    }
}
