package com.javaagent.mes.schedule;

import java.math.BigDecimal;

import com.javaagent.mes.schedule.ScheduleModels.AcceptedScore;

public final class ScoreReconciliation {

    private ScoreReconciliation() {
    }

    public static AcceptedScore accept(BigDecimal javaScore, BigDecimal agentScore) {
        boolean mismatch = agentScore != null && javaScore.compareTo(agentScore) != 0;
        return new AcceptedScore(javaScore, mismatch);
    }
}
