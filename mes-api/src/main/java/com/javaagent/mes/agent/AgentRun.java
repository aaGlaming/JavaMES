package com.javaagent.mes.agent;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("agent_run")
public class AgentRun {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private String runKey;
    private BigDecimal agentWeightedTardiness;
    private Boolean degraded;
    private String proposalSequence;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public String getRunKey() { return runKey; }
    public void setRunKey(String runKey) { this.runKey = runKey; }
    public BigDecimal getAgentWeightedTardiness() { return agentWeightedTardiness; }
    public void setAgentWeightedTardiness(BigDecimal agentWeightedTardiness) { this.agentWeightedTardiness = agentWeightedTardiness; }
    public Boolean getDegraded() { return degraded; }
    public void setDegraded(Boolean degraded) { this.degraded = degraded; }
    public String getProposalSequence() { return proposalSequence; }
    public void setProposalSequence(String proposalSequence) { this.proposalSequence = proposalSequence; }
}
