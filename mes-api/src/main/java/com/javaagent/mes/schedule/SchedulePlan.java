package com.javaagent.mes.schedule;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("schedule_plan")
public class SchedulePlan {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String source;
    private String sequenceText;
    private BigDecimal weightedTardiness;
    private BigDecimal makespanHours;
    private BigDecimal agentWeightedTardiness;
    private Boolean scoreMismatch;
    private Boolean degraded;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getSequenceText() { return sequenceText; }
    public void setSequenceText(String sequenceText) { this.sequenceText = sequenceText; }
    public BigDecimal getWeightedTardiness() { return weightedTardiness; }
    public void setWeightedTardiness(BigDecimal weightedTardiness) { this.weightedTardiness = weightedTardiness; }
    public BigDecimal getMakespanHours() { return makespanHours; }
    public void setMakespanHours(BigDecimal makespanHours) { this.makespanHours = makespanHours; }
    public BigDecimal getAgentWeightedTardiness() { return agentWeightedTardiness; }
    public void setAgentWeightedTardiness(BigDecimal agentWeightedTardiness) { this.agentWeightedTardiness = agentWeightedTardiness; }
    public Boolean getScoreMismatch() { return scoreMismatch; }
    public void setScoreMismatch(Boolean scoreMismatch) { this.scoreMismatch = scoreMismatch; }
    public Boolean getDegraded() { return degraded; }
    public void setDegraded(Boolean degraded) { this.degraded = degraded; }
}
