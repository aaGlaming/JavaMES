package com.javaagent.mes.ops;

import java.sql.Connection;
import java.time.Duration;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.javaagent.mes.api.ApiModels.OpsStatus;

@Service
public class OpsService {

    private final DataSource dataSource;
    private final RestClient restClient;

    public OpsService(DataSource dataSource, @Value("${agent.base-url}") String agentBaseUrl) {
        this.dataSource = dataSource;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));
        this.restClient = RestClient.builder().baseUrl(agentBaseUrl).requestFactory(factory).build();
    }

    public OpsStatus status() {
        boolean mysqlUp = pingMysql();
        Probe python = probePython();
        return new OpsStatus("UP", python.up(), mysqlUp, python.llmMode(), "demo-bottleneck");
    }

    private boolean pingMysql() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.createStatement().execute("SELECT 1");
        } catch (Exception exception) {
            return false;
        }
    }

    private Probe probePython() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = restClient.get().uri("/health").retrieve().body(Map.class);
            if (body == null) {
                return new Probe(false, "unknown");
            }
            Object mode = body.get("llmMode");
            return new Probe(true, mode == null ? "unknown" : mode.toString());
        } catch (RuntimeException exception) {
            return new Probe(false, "unknown");
        }
    }

    private record Probe(boolean up, String llmMode) {
    }
}
