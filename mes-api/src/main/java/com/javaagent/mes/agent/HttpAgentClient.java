package com.javaagent.mes.agent;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.javaagent.mes.agent.AgentPayloads.RunRequest;
import com.javaagent.mes.agent.AgentPayloads.RunResponse;

@Component
public class HttpAgentClient {

    private final RestClient restClient;

    public HttpAgentClient(@Value("${agent.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public RunResponse run(RunRequest request) {
        return restClient.post()
                .uri("/v1/runs")
                .body(request)
                .retrieve()
                .body(RunResponse.class);
    }
}
