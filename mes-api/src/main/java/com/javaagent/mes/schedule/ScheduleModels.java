package com.javaagent.mes.schedule;

import java.math.BigDecimal;
import java.util.List;

public final class ScheduleModels {

    private ScheduleModels() {
    }

    public record OrderSnapshot(Long id, String code, BigDecimal processHours, BigDecimal dueHour, int weight) {
    }

    public record Score(BigDecimal weightedTardiness, BigDecimal makespanHours) {
    }

    public record OperationSlot(
            Long orderId,
            String orderCode,
            Long machineId,
            String machineCode,
            BigDecimal startHour,
            BigDecimal endHour) {
    }

    public record ScheduleDraft(List<String> sequence, Score score, List<OperationSlot> operations) {
    }

    public record AcceptedScore(BigDecimal storedScore, boolean scoreMismatch) {
    }
}
