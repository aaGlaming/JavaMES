package com.javaagent.mes.web;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaagent.mes.schedule.RuleScheduleService;
import com.javaagent.mes.schedule.RuleScheduleService.RuleScheduleView;

@RestController
@RequestMapping("/api")
public class RuleScheduleController {

    private final RuleScheduleService ruleScheduleService;

    public RuleScheduleController(RuleScheduleService ruleScheduleService) {
        this.ruleScheduleService = ruleScheduleService;
    }

    @PostMapping("/schedules/rule")
    public RuleScheduleView rule() {
        return ruleScheduleService.create();
    }
}
