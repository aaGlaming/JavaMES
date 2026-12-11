package com.javaagent.mes.agent;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("agent_tool_call")
public class AgentToolCall {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long runId;
    private Integer callOrder;
    private String toolName;
    private String argumentsJson;
    private String resultSummary;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRunId() { return runId; }
    public void setRunId(Long runId) { this.runId = runId; }
    public Integer getCallOrder() { return callOrder; }
    public void setCallOrder(Integer callOrder) { this.callOrder = callOrder; }
    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }
    public String getArgumentsJson() { return argumentsJson; }
    public void setArgumentsJson(String argumentsJson) { this.argumentsJson = argumentsJson; }
    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
}
