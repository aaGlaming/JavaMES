package com.javaagent.mes.schedule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javaagent.mes.agent.AgentRun;
import com.javaagent.mes.agent.AgentRunMapper;
import com.javaagent.mes.agent.AgentToolCall;
import com.javaagent.mes.agent.AgentToolCallMapper;
import com.javaagent.mes.agent.HttpAgentClient;
import com.javaagent.mes.agent.AgentPayloads.MachinePayload;
import com.javaagent.mes.agent.AgentPayloads.OrderPayload;
import com.javaagent.mes.agent.AgentPayloads.Proposal;
import com.javaagent.mes.agent.AgentPayloads.RulePlanPayload;
import com.javaagent.mes.agent.AgentPayloads.RunRequest;
import com.javaagent.mes.agent.AgentPayloads.RunResponse;
import com.javaagent.mes.agent.AgentPayloads.ToolPayload;
import com.javaagent.mes.order.WorkCenter;
import com.javaagent.mes.order.WorkCenterMapper;
import com.javaagent.mes.order.WorkOrder;
import com.javaagent.mes.order.WorkOrderMapper;
import com.javaagent.mes.schedule.ScheduleModels.AcceptedScore;
import com.javaagent.mes.schedule.ScheduleModels.OperationSlot;
import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;

@Service
public class AgentScheduleService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkCenterMapper workCenterMapper;
    private final SchedulePlanMapper schedulePlanMapper;
    private final ScheduleOperationMapper scheduleOperationMapper;
    private final AgentRunMapper agentRunMapper;
    private final AgentToolCallMapper agentToolCallMapper;
    private final EarliestDueDateStrategy strategy;
    private final ScheduleScorer scorer = new ScheduleScorer();
    private final ScheduleValidator validator = new ScheduleValidator();
    private final HttpAgentClient agentClient;
    private final ObjectMapper objectMapper;

    public AgentScheduleService(
            WorkOrderMapper workOrderMapper,
            WorkCenterMapper workCenterMapper,
            SchedulePlanMapper schedulePlanMapper,
            ScheduleOperationMapper scheduleOperationMapper,
            AgentRunMapper agentRunMapper,
            AgentToolCallMapper agentToolCallMapper,
            EarliestDueDateStrategy strategy,
            HttpAgentClient agentClient,
            ObjectMapper objectMapper) {
        this.workOrderMapper = workOrderMapper;
        this.workCenterMapper = workCenterMapper;
        this.schedulePlanMapper = schedulePlanMapper;
        this.scheduleOperationMapper = scheduleOperationMapper;
        this.agentRunMapper = agentRunMapper;
        this.agentToolCallMapper = agentToolCallMapper;
        this.strategy = strategy;
        this.agentClient = agentClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AgentScheduleView create() {
        List<OrderSnapshot> orders = loadOrders();
        WorkCenter machine = workCenterMapper.selectOne(new LambdaQueryWrapper<WorkCenter>().orderByAsc(WorkCenter::getCode).last("LIMIT 1"));
        if (machine == null) {
            throw new InvalidScheduleException("没有可用机器");
        }
        ScheduleDraft rule = strategy.plan(orders, machine.getId(), machine.getCode());
        RunResponse response = callAgent(orders, machine, rule);
        List<String> sequence = response.proposal().sequence();
        validator.requireExactSet(sequence, orders.stream().map(OrderSnapshot::code).toList());
        ScheduleDraft draft = scorer.layout(sequence, orders, machine.getId(), machine.getCode());
        validator.requireNoOverlap(draft.operations());
        AcceptedScore accepted = ScoreReconciliation.accept(draft.score().weightedTardiness(), response.agentWeightedTardiness());
        return save(draft, accepted, response);
    }

    private RunResponse callAgent(List<OrderSnapshot> orders, WorkCenter machine, ScheduleDraft rule) {
        RunRequest request = new RunRequest(
                UUID.randomUUID().toString(),
                orders.stream()
                        .map(order -> new OrderPayload(order.code(), order.processHours(), order.dueHour(), order.weight()))
                        .toList(),
                List.of(new MachinePayload(machine.getId(), machine.getCode(), machine.getName())),
                new RulePlanPayload(rule.sequence(), rule.score().weightedTardiness()));
        try {
            RunResponse response = agentClient.run(request);
            if (response == null || response.proposal() == null || response.proposal().sequence() == null) {
                return degraded(rule);
            }
            return response;
        } catch (RuntimeException exception) {
            return degraded(rule);
        }
    }

    private RunResponse degraded(ScheduleDraft rule) {
        return new RunResponse(new Proposal(rule.sequence()), List.of(), null, true);
    }

    private AgentScheduleView save(ScheduleDraft draft, AcceptedScore accepted, RunResponse response) {
        SchedulePlan plan = new SchedulePlan();
        plan.setSource("AGENT");
        plan.setSequenceText(String.join(",", draft.sequence()));
        plan.setWeightedTardiness(accepted.storedScore());
        plan.setMakespanHours(draft.score().makespanHours());
        plan.setAgentWeightedTardiness(response.agentWeightedTardiness());
        plan.setScoreMismatch(accepted.scoreMismatch());
        plan.setDegraded(response.degraded());
        schedulePlanMapper.insert(plan);

        List<OperationView> operations = new ArrayList<>();
        int seq = 1;
        for (OperationSlot slot : draft.operations()) {
            ScheduleOperation operation = new ScheduleOperation();
            operation.setPlanId(plan.getId());
            operation.setOrderId(slot.orderId());
            operation.setOrderCode(slot.orderCode());
            operation.setMachineId(slot.machineId());
            operation.setMachineCode(slot.machineCode());
            operation.setStartHour(slot.startHour());
            operation.setEndHour(slot.endHour());
            operation.setSeqNo(seq++);
            scheduleOperationMapper.insert(operation);
            operations.add(new OperationView(
                    operation.getOrderId(),
                    operation.getMachineId(),
                    operation.getOrderCode(),
                    operation.getMachineCode(),
                    operation.getStartHour(),
                    operation.getEndHour()));
        }

        AgentRun run = new AgentRun();
        run.setPlanId(plan.getId());
        run.setRunKey(UUID.randomUUID().toString());
        run.setAgentWeightedTardiness(response.agentWeightedTardiness());
        run.setDegraded(response.degraded());
        run.setProposalSequence(String.join(",", draft.sequence()));
        agentRunMapper.insert(run);
        int order = 1;
        if (response.trace() != null) {
            for (ToolPayload tool : response.trace()) {
                AgentToolCall call = new AgentToolCall();
                call.setRunId(run.getId());
                call.setCallOrder(order++);
                call.setToolName(tool.tool());
                call.setArgumentsJson(writeJson(tool.arguments()));
                call.setResultSummary(tool.summary() == null ? "" : tool.summary());
                agentToolCallMapper.insert(call);
            }
        }
        return new AgentScheduleView(
                plan.getId(),
                plan.getSource(),
                split(plan.getSequenceText()),
                plan.getWeightedTardiness(),
                plan.getMakespanHours(),
                operations,
                plan.getAgentWeightedTardiness(),
                Boolean.TRUE.equals(plan.getScoreMismatch()),
                Boolean.TRUE.equals(plan.getDegraded()),
                null,
                run.getId());
    }

    private List<OrderSnapshot> loadOrders() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>().orderByAsc(WorkOrder::getCode))
                .stream()
                .map(order -> new OrderSnapshot(order.getId(), order.getCode(), order.getProcessHours(), order.getDueHour(), order.getWeight()))
                .toList();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value == null ? java.util.Map.of() : value);
        } catch (JsonProcessingException exception) {
            return "{}";
        }
    }

    private List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.asList(text.split(","));
    }

    public record OperationView(
            Long orderId,
            Long machineId,
            String orderCode,
            String machineCode,
            BigDecimal startHour,
            BigDecimal endHour) {
    }

    public record AgentScheduleView(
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
}
