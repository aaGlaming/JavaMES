package com.javaagent.mes.schedule;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.javaagent.mes.schedule.ScheduleModels.OperationSlot;

public class ScheduleValidator {

    public void requireExactSet(List<String> sequence, List<String> orderCodes) {
        if (orderCodes.isEmpty() && sequence.isEmpty()) {
            return;
        }
        Set<String> expected = new HashSet<>(orderCodes);
        Set<String> actual = new HashSet<>(sequence);
        if (sequence.size() != actual.size()) {
            throw new InvalidScheduleException("序列有重复工单");
        }
        if (!expected.equals(actual)) {
            throw new InvalidScheduleException("序列必须包含且仅包含全部工单");
        }
    }

    public void requireNoOverlap(List<OperationSlot> operations) {
        Map<String, List<OperationSlot>> byMachine = operations.stream()
                .collect(Collectors.groupingBy(OperationSlot::machineCode));
        for (List<OperationSlot> slots : byMachine.values()) {
            List<OperationSlot> ordered = new ArrayList<>(slots);
            ordered.sort(Comparator.comparing(OperationSlot::startHour));
            for (int i = 1; i < ordered.size(); i++) {
                BigDecimal previousEnd = ordered.get(i - 1).endHour();
                BigDecimal nextStart = ordered.get(i).startHour();
                if (nextStart.compareTo(previousEnd) < 0) {
                    throw new InvalidScheduleException("同一机器上的工序重叠");
                }
            }
        }
    }
}
