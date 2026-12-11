package com.javaagent.mes.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaagent.mes.api.ApiModels.AgentRunView;
import com.javaagent.mes.api.ApiModels.OpsStatus;
import com.javaagent.mes.api.ApiModels.ScheduleView;
import com.javaagent.mes.ops.OpsService;
import com.javaagent.mes.schedule.ScheduleService;

@RestController
@RequestMapping("/api")
public class MesController {

    private final ScheduleService scheduleService;
    private final OpsService opsService;

    public MesController(ScheduleService scheduleService, OpsService opsService) {
        this.scheduleService = scheduleService;
        this.opsService = opsService;
    }

    @GetMapping("/schedules/{id}")
    public ScheduleView schedule(@PathVariable Long id) {
        return scheduleService.findSchedule(id);
    }

    @GetMapping("/agent-runs/{id}")
    public AgentRunView run(@PathVariable Long id) {
        return scheduleService.findRun(id);
    }

    @GetMapping("/ops/status")
    public OpsStatus status() {
        return opsService.status();
    }
}
