package com.javaagent.mes.schedule;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("schedule_operation")
public class ScheduleOperation {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Long orderId;
    private String orderCode;
    private Long machineId;
    private String machineCode;
    private BigDecimal startHour;
    private BigDecimal endHour;
    private Integer seqNo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public String getMachineCode() { return machineCode; }
    public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
    public BigDecimal getStartHour() { return startHour; }
    public void setStartHour(BigDecimal startHour) { this.startHour = startHour; }
    public BigDecimal getEndHour() { return endHour; }
    public void setEndHour(BigDecimal endHour) { this.endHour = endHour; }
    public Integer getSeqNo() { return seqNo; }
    public void setSeqNo(Integer seqNo) { this.seqNo = seqNo; }
}
