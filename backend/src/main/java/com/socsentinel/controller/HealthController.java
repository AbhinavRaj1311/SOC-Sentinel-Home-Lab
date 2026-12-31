package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.integration.WazuhApiClient;
import com.socsentinel.integration.WazuhConnectionStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final DataSource dataSource;
    private final WazuhApiClient wazuhApiClient;

    public HealthController(DataSource dataSource, WazuhApiClient wazuhApiClient) {
        this.dataSource = dataSource;
        this.wazuhApiClient = wazuhApiClient;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        boolean dbUp = isDatabaseReachable();
        WazuhConnectionStatus wazuh = wazuhApiClient.getConnectionStatus();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service", "soc-sentinel-backend");
        payload.put("status", dbUp ? "UP" : "DEGRADED");
        payload.put("database", dbUp ? "CONNECTED" : "DISCONNECTED");
        payload.put("wazuh", wazuh.status());
        payload.put("wazuhMessage", wazuh.message());

        return ResponseEntity.ok(ApiResponse.ok("Health check completed", payload));
    }

    private boolean isDatabaseReachable() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (Exception ex) {
            return false;
        }
    }
}
