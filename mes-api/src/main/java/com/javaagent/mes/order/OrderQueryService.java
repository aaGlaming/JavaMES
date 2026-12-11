package com.javaagent.mes.order;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

@Service
public class OrderQueryService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkCenterMapper workCenterMapper;

    public OrderQueryService(WorkOrderMapper workOrderMapper, WorkCenterMapper workCenterMapper) {
        this.workOrderMapper = workOrderMapper;
        this.workCenterMapper = workCenterMapper;
    }

    public List<OrderView> orders() {
        return workOrderMapper.selectList(new LambdaQueryWrapper<WorkOrder>().orderByAsc(WorkOrder::getCode))
                .stream()
                .map(order -> new OrderView(order.getId(), order.getCode(), order.getProcessHours(), order.getDueHour(), order.getWeight()))
                .toList();
    }

    public List<MachineView> machines() {
        return workCenterMapper.selectList(new LambdaQueryWrapper<WorkCenter>().orderByAsc(WorkCenter::getCode))
                .stream()
                .map(machine -> new MachineView(machine.getId(), machine.getCode(), machine.getName()))
                .toList();
    }

    public record OrderView(Long id, String code, BigDecimal processHours, BigDecimal dueHour, Integer weight) {
    }

    public record MachineView(Long id, String code, String name) {
    }
}
