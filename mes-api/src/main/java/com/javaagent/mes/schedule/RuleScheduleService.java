package com.javaagent.mes.schedule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.javaagent.mes.order.WorkCenter;
import com.javaagent.mes.order.WorkCenterMapper;
import com.javaagent.mes.order.WorkOrder;
import com.javaagent.mes.order.WorkOrderMapper;
import com.javaagent.mes.schedule.ScheduleModels.OperationSlot;
import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;

@Service
public class RuleScheduleService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkCenterMapper workCenterMapper;
    private final SchedulePlanMapper schedulePlanMapper;
    private final ScheduleOperationMapper scheduleOperationMapper;
    private final EarliestDueDateStrategy strategy;

    public RuleScheduleService(
            WorkOrderMapper workOrderMapper,
            WorkCenterMapper workCenterMapper,
            SchedulePlanMapper schedulePlanMapper,
            ScheduleOperationMapper scheduleOperationMapper,
            EarliestDueDateStrategy strategy) {
        this.workOrderMapper = workOrderMapper;
        this.workCenterMapper = workCenterMapper;
        this.schedulePlanMapper = schedulePlanMapper;
        this.scheduleOperationMapper = scheduleOperationMapper;
        this.strategy = strategy;
    }

    @Transactional
    public RuleScheduleView create() {
        List<OrderSnapshot> orders = workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>().orderByAsc(WorkOrder::getCode))
                .stream()
                .map(order -> new OrderSnapshot(order.getId(), order.getCode(), order.getProcessHours(), order.getDueHour(), order.getWeight()))
                .toList();
        WorkCenter machine = workCenterMapper.selectOne(new LambdaQueryWrapper<WorkCenter>().orderByAsc(WorkCenter::getCode).last("LIMIT 1"));
        if (machine == null) {
            throw new InvalidScheduleException("没有可用机器");
        }
        ScheduleDraft draft = strategy.plan(orders, machine.getId(), machine.getCode());
        SchedulePlan plan = new SchedulePlan();
        plan.setSource("RULE");
        plan.setSequenceText(String.join(",", draft.sequence()));
        plan.setWeightedTardiness(draft.score().weightedTardiness());
        plan.setMakespanHours(draft.score().makespanHours());
        plan.setScoreMismatch(false);
        plan.setDegraded(false);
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
        return new RuleScheduleView(
                plan.getId(),
                plan.getSource(),
                split(plan.getSequenceText()),
                plan.getWeightedTardiness(),
                plan.getMakespanHours(),
                operations,
                null,
                false,
                false,
                null,
                null);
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

    public record RuleScheduleView(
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
