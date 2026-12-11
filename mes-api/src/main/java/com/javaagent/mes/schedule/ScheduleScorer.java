package com.javaagent.mes.schedule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.javaagent.mes.schedule.ScheduleModels.OperationSlot;
import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;
import com.javaagent.mes.schedule.ScheduleModels.Score;

public class ScheduleScorer {

    public ScheduleDraft layout(List<String> sequence, List<OrderSnapshot> orders, Long machineId, String machineCode) {
        Map<String, OrderSnapshot> byCode = new LinkedHashMap<>();
        for (OrderSnapshot order : orders) {
            byCode.put(order.code(), order);
        }
        BigDecimal cursor = BigDecimal.ZERO;
        BigDecimal weighted = BigDecimal.ZERO;
        List<OperationSlot> operations = new ArrayList<>();
        for (String code : sequence) {
            OrderSnapshot order = byCode.get(code);
            if (order == null) {
                throw new InvalidScheduleException("序列包含未知工单: " + code);
            }
            BigDecimal end = cursor.add(order.processHours());
            BigDecimal late = end.subtract(order.dueHour());
            if (late.signum() < 0) {
                late = BigDecimal.ZERO;
            }
            weighted = weighted.add(late.multiply(BigDecimal.valueOf(order.weight())));
            operations.add(new OperationSlot(order.id(), order.code(), machineId, machineCode, cursor, end));
            cursor = end;
        }
        return new ScheduleDraft(List.copyOf(sequence), new Score(weighted, cursor), List.copyOf(operations));
    }
}
