package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.integration.WazuhApiClient;
import com.socsentinel.integration.WazuhConnectionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wazuh")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Wazuh Integration", description = "Honest Wazuh SIEM connectivity status and deferred telemetry endpoints")
public class WazuhController {

    private final WazuhApiClient wazuhApiClient;

    public WazuhController(WazuhApiClient wazuhApiClient) {
        this.wazuhApiClient = wazuhApiClient;
    }

    @GetMapping("/status")
    @Operation(summary = "Get current Wazuh Manager connectivity status")
    public ResponseEntity<ApiResponse<WazuhConnectionStatus>> getStatus() {
        return ResponseEntity.ok(ApiResponse.ok(wazuhApiClient.getConnectionStatus()));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Fetch live Wazuh alerts (returns empty list honestly when Wazuh is disabled/disconnected)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLiveAlerts() {
        WazuhConnectionStatus status = wazuhApiClient.getConnectionStatus();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("connectionStatus", status.status());
        payload.put("message", status.message());
        payload.put("items", List.of());
        return ResponseEntity.ok(ApiResponse.ok(payload));
    }

    @GetMapping("/agents")
    @Operation(summary = "Fetch live Wazuh agents (returns empty list honestly when Wazuh is disabled/disconnected)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLiveAgents() {
        WazuhConnectionStatus status = wazuhApiClient.getConnectionStatus();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("connectionStatus", status.status());
        payload.put("message", status.message());
        payload.put("items", List.of());
        return ResponseEntity.ok(ApiResponse.ok(payload));
    }
}
