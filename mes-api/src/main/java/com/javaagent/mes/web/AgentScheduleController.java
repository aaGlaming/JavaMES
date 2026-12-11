package com.javaagent.mes.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaagent.mes.schedule.AgentScheduleService;
import com.javaagent.mes.schedule.AgentScheduleService.AgentScheduleView;

@RestController
@RequestMapping("/api")
public class AgentScheduleController {

    private final AgentScheduleService agentScheduleService;

    public AgentScheduleController(AgentScheduleService agentScheduleService) {
        this.agentScheduleService = agentScheduleService;
    }

    @PostMapping("/agent/schedules")
    public AgentScheduleView agent() {
        return agentScheduleService.create();
    }
}
