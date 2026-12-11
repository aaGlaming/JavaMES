package com.javaagent.mes.schedule;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javaagent.mes.agent.AgentRun;
import com.javaagent.mes.agent.AgentRunMapper;
import com.javaagent.mes.agent.AgentToolCall;
import com.javaagent.mes.agent.AgentToolCallMapper;
import com.javaagent.mes.api.ApiModels.AgentRunView;
import com.javaagent.mes.api.ApiModels.MachineView;
import com.javaagent.mes.api.ApiModels.OperationView;
import com.javaagent.mes.api.ApiModels.OrderView;
import com.javaagent.mes.api.ApiModels.ScheduleView;
import com.javaagent.mes.api.ApiModels.ToolCallView;
import com.javaagent.mes.api.NotFoundException;
import com.javaagent.mes.order.WorkCenter;
import com.javaagent.mes.order.WorkCenterMapper;
import com.javaagent.mes.order.WorkOrder;
import com.javaagent.mes.order.WorkOrderMapper;

@Service
public class ScheduleService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkCenterMapper workCenterMapper;
    private final SchedulePlanMapper schedulePlanMapper;
    private final ScheduleOperationMapper scheduleOperationMapper;
    private final AgentRunMapper agentRunMapper;
    private final AgentToolCallMapper agentToolCallMapper;

    public ScheduleService(
            WorkOrderMapper workOrderMapper,
            WorkCenterMapper workCenterMapper,
            SchedulePlanMapper schedulePlanMapper,
            ScheduleOperationMapper scheduleOperationMapper,
            AgentRunMapper agentRunMapper,
            AgentToolCallMapper agentToolCallMapper) {
        this.workOrderMapper = workOrderMapper;
        this.workCenterMapper = workCenterMapper;
        this.schedulePlanMapper = schedulePlanMapper;
        this.scheduleOperationMapper = scheduleOperationMapper;
        this.agentRunMapper = agentRunMapper;
        this.agentToolCallMapper = agentToolCallMapper;
    }

    public List<OrderView> orders() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>().orderByAsc(WorkOrder::getCode))
                .stream()
                .map(order -> new OrderView(order.getId(), order.getCode(), order.getProcessHours(), order.getDueHour(), order.getWeight()))
                .toList();
    }

    public List<MachineView> machines() {
        return workCenterMapper.selectList(new LambdaQueryWrapper<WorkCenter>().orderByAsc(WorkCenter::getCode))
                .stream()
                .map(machine -> new MachineView(machine.getId(), machine.getCode(), machine.getName()))
                .toList();
    }

    public ScheduleView findSchedule(Long id) {
        SchedulePlan plan = schedulePlanMapper.selectById(id);
        if (plan == null) {
            throw new NotFoundException("排程不存在");
        }
        List<ScheduleOperation> operations = scheduleOperationMapper.selectList(
                new LambdaQueryWrapper<ScheduleOperation>()
                        .eq(ScheduleOperation::getPlanId, id)
                        .orderByAsc(ScheduleOperation::getSeqNo));
        Long agentRunId = null;
        AgentRun run = agentRunMapper.selectOne(new LambdaQueryWrapper<AgentRun>().eq(AgentRun::getPlanId, id));
        if (run != null) {
            agentRunId = run.getId();
        }
        return toView(plan, operations, agentRunId);
    }

    public AgentRunView findRun(Long id) {
        AgentRun run = agentRunMapper.selectById(id);
        if (run == null) {
            throw new NotFoundException("轨迹不存在");
        }
        List<AgentToolCall> calls = agentToolCallMapper.selectList(
                new LambdaQueryWrapper<AgentToolCall>()
                        .eq(AgentToolCall::getRunId, id)
                        .orderByAsc(AgentToolCall::getCallOrder));
        List<ToolCallView> trace = calls.stream()
                .map(call -> new ToolCallView(call.getCallOrder(), call.getToolName(), call.getArgumentsJson(), call.getResultSummary()))
                .toList();
        return new AgentRunView(
                run.getId(),
                run.getPlanId(),
                split(run.getProposalSequence()),
                run.getAgentWeightedTardiness(),
                Boolean.TRUE.equals(run.getDegraded()),
                trace);
    }

    private ScheduleView toView(SchedulePlan plan, List<ScheduleOperation> operations, Long agentRunId) {
        List<OperationView> views = operations.stream()
                .map(operation -> new OperationView(
                        operation.getOrderId(),
                        operation.getMachineId(),
                        operation.getOrderCode(),
                        operation.getMachineCode(),
                        operation.getStartHour(),
                        operation.getEndHour()))
                .toList();
        return new ScheduleView(
                plan.getId(),
                plan.getSource(),
                split(plan.getSequenceText()),
                plan.getWeightedTardiness(),
                plan.getMakespanHours(),
                views,
                plan.getAgentWeightedTardiness(),
                Boolean.TRUE.equals(plan.getScoreMismatch()),
                Boolean.TRUE.equals(plan.getDegraded()),
                null,
                agentRunId);
    }

    private List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.asList(text.split(","));
    }
}
