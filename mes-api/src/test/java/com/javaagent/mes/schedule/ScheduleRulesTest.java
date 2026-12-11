package com.javaagent.mes.schedule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javaagent.mes.schedule.ScheduleModels.AcceptedScore;
import com.javaagent.mes.schedule.ScheduleModels.OperationSlot;
import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;

class ScheduleRulesTest {

    private final List<OrderSnapshot> orders = loadOrders();
    private final ScheduleScorer scorer = new ScheduleScorer();
    private final ScheduleValidator validator = new ScheduleValidator();
    private final EarliestDueDateStrategy strategy = new EarliestDueDateStrategy();

    @Test
    void emptySequenceScoresZero() {
        ScheduleDraft draft = scorer.layout(List.of(), List.of(), 1L, "M1");
        assertEquals(0, draft.score().weightedTardiness().compareTo(BigDecimal.ZERO));
        assertTrue(draft.operations().isEmpty());
    }

    @Test
    void earliestDueDateScoresSeven() {
        ScheduleDraft draft = strategy.plan(orders, 1L, "M1");
        assertEquals(List.of("J1", "J2", "J3"), draft.sequence());
        assertEquals(0, draft.score().weightedTardiness().compareTo(new BigDecimal("7")));
        assertEquals(0, draft.score().makespanHours().compareTo(new BigDecimal("9")));
    }

    @Test
    void movedHeavyOrderScoresFour() {
        ScheduleDraft draft = scorer.layout(List.of("J2", "J1", "J3"), orders, 1L, "M1");
        assertEquals(0, draft.score().weightedTardiness().compareTo(new BigDecimal("4")));
        assertEquals(0, draft.score().makespanHours().compareTo(new BigDecimal("9")));
    }

    @Test
    void missingOrDuplicateSequenceIsRejected() {
        List<String> codes = orders.stream().map(OrderSnapshot::code).toList();
        assertThrows(InvalidScheduleException.class, () -> validator.requireExactSet(List.of("J1", "J2"), codes));
        assertThrows(InvalidScheduleException.class, () -> validator.requireExactSet(List.of("J1", "J1", "J2"), codes));
    }

    @Test
    void overlappingOperationsAreRejected() {
        List<OperationSlot> overlap = List.of(
                slot("J1", "0", "4"),
                slot("J2", "3", "6"));
        assertThrows(InvalidScheduleException.class, () -> validator.requireNoOverlap(overlap));
        List<OperationSlot> touching = List.of(
                slot("J1", "0", "4"),
                slot("J2", "4", "7"));
        validator.requireNoOverlap(touching);
    }

    @Test
    void javaScoreWinsWhenAgentDisagrees() {
        AcceptedScore accepted = ScoreReconciliation.accept(new BigDecimal("4"), new BigDecimal("9"));
        assertTrue(accepted.scoreMismatch());
        assertEquals(0, accepted.storedScore().compareTo(new BigDecimal("4")));
        assertFalse(ScoreReconciliation.accept(new BigDecimal("4"), new BigDecimal("4.0")).scoreMismatch());
        assertFalse(ScoreReconciliation.accept(new BigDecimal("4"), null).scoreMismatch());
    }

    private static OperationSlot slot(String code, String start, String end) {
        return new OperationSlot(null, code, 1L, "M1", new BigDecimal(start), new BigDecimal(end));
    }

    private static List<OrderSnapshot> loadOrders() {
        try {
            Path fromModule = Path.of("..", "contracts", "fixtures", "demo-bottleneck.json");
            Path path = Files.exists(fromModule) ? fromModule : Path.of("contracts", "fixtures", "demo-bottleneck.json");
            JsonNode root = new ObjectMapper().readTree(path.toFile());
            return java.util.stream.StreamSupport.stream(root.get("orders").spliterator(), false)
                    .map(node -> new OrderSnapshot(
                            null,
                            node.get("code").asText(),
                            node.get("processHours").decimalValue(),
                            node.get("dueHour").decimalValue(),
                            node.get("weight").asInt()))
                    .toList();
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}
