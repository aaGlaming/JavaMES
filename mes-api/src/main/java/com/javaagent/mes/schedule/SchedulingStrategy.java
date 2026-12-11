package com.javaagent.mes.schedule;

import java.util.List;

import com.javaagent.mes.schedule.ScheduleModels.OrderSnapshot;
import com.javaagent.mes.schedule.ScheduleModels.ScheduleDraft;

public interface SchedulingStrategy {

    ScheduleDraft plan(List<OrderSnapshot> orders, Long machineId, String machineCode);
}
