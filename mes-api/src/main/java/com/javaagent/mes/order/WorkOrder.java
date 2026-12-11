package com.javaagent.mes.order;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private BigDecimal processHours;
    private BigDecimal dueHour;
    private Integer weight;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public BigDecimal getProcessHours() { return processHours; }
    public void setProcessHours(BigDecimal processHours) { this.processHours = processHours; }
    public BigDecimal getDueHour() { return dueHour; }
    public void setDueHour(BigDecimal dueHour) { this.dueHour = dueHour; }
    public Integer getWeight() { return weight; }
    public void setWeight(Integer weight) { this.weight = weight; }
}
