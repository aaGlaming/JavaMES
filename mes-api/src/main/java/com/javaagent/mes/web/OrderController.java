package com.javaagent.mes.web;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaagent.mes.order.OrderQueryService;
import com.javaagent.mes.order.OrderQueryService.MachineView;
import com.javaagent.mes.order.OrderQueryService.OrderView;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderQueryService orderQueryService;

    public OrderController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/orders")
    public List<OrderView> orders() {
        return orderQueryService.orders();
    }

    @GetMapping("/machines")
    public List<MachineView> machines() {
        return orderQueryService.machines();
    }
}
