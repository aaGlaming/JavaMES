package com.javaagent.mes.schedule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;

@Component
public class EarliestDueDateStrategy implements SchedulingStrategy {

    private final ScheduleScorer scorer = new ScheduleScorer();

    @Override
    public ScheduleDraft plan(List<OrderSnapshot> orders, Long machineId, String machineCode) {
        List<OrderSnapshot> sorted = new ArrayList<>(orders);
        sorted.sort(Comparator.comparing(OrderSnapshot::dueHour).thenComparing(OrderSnapshot::code));
        List<String> sequence = sorted.stream().map(OrderSnapshot::code).toList();
        return scorer.layout(sequence, orders, machineId, machineCode);
    }
}
