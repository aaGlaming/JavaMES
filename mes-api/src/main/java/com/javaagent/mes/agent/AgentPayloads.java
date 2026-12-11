package com.javaagent.mes.agent;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class AgentPayloads {

    private AgentPayloads() {
    }

    public record OrderPayload(String code, BigDecimal processHours, BigDecimal dueHour, int weight) {
    }

    public record MachinePayload(Long id, String code, String name) {
    }

    public record RulePlanPayload(List<String> sequence, BigDecimal weightedTardiness) {
    }

    public record RunRequest(
            String runId,
            List<OrderPayload> orders,
            List<MachinePayload> machines,
            RulePlanPayload rulePlan) {
    }

    public record ToolPayload(String tool, Map<String, Object> arguments, String summary) {
    }

    public record Proposal(List<String> sequence) {
    }

    public record RunResponse(
            Proposal proposal,
            List<ToolPayload> trace,
            BigDecimal agentWeightedTardiness,
            boolean degraded) {
    }
}
