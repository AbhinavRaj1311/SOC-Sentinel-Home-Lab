package com.socsentinel.integration;

import com.socsentinel.config.WazuhProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;

/**
 * Low-level server-side client for Wazuh Manager REST API calls.
 * Never exposes credentials to the React frontend and reports honest connectivity states.
 */
@Service
public class WazuhApiClient {

    private static final Logger log = LoggerFactory.getLogger(WazuhApiClient.class);

    private final WazuhProperties properties;
    private final WazuhAuthenticationService authService;
    private volatile Instant lastCheckedAt;
    private volatile Instant lastSuccessfulSyncAt;
    private volatile String lastErrorMessage;

    public WazuhApiClient(WazuhProperties properties, WazuhAuthenticationService authService) {
        this.properties = properties;
        this.authService = authService;
    }

    public WazuhConnectionStatus getConnectionStatus() {
        this.lastCheckedAt = Instant.now();
        if (!properties.isEnabled()) {
            return new WazuhConnectionStatus(
                    false,
                    "DISABLED",
                    properties.getApiUrl(),
                    "Wazuh integration is disabled (WAZUH_ENABLED=false). Ready to activate when a Wazuh Manager is available.",
                    lastCheckedAt,
                    lastSuccessfulSyncAt
            );
        }

        try {
            String token = authService.getValidToken();
            RestClient client = authService.buildClient();
            client.get()
                    .uri("/")
                    .header("Authorization", "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .toBodilessEntity();

            this.lastErrorMessage = null;
            this.lastSuccessfulSyncAt = Instant.now();
            return new WazuhConnectionStatus(
                    true,
                    "CONNECTED",
                    properties.getApiUrl(),
                    "Connected to Wazuh Manager REST API.",
                    lastCheckedAt,
                    lastSuccessfulSyncAt
            );
        } catch (Exception ex) {
            this.lastErrorMessage = ex.getMessage();
            log.warn("Wazuh Manager connectivity check failed: {}", ex.getMessage());
            authService.clearToken();
            return new WazuhConnectionStatus(
                    true,
                    "DISCONNECTED",
                    properties.getApiUrl(),
                    "Unable to reach Wazuh Manager: " + (lastErrorMessage != null ? lastErrorMessage : "connection failed"),
                    lastCheckedAt,
                    lastSuccessfulSyncAt
            );
        }
    }

    public String get(String path) {
        if (!properties.isEnabled()) {
            throw new IllegalStateException("Wazuh integration is disabled.");
        }
        String token = authService.getValidToken();
        RestClient client = authService.buildClient();
        String body = client.get()
                .uri(path)
                .header("Authorization", "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
        this.lastSuccessfulSyncAt = Instant.now();
        return body;
    }

    public void markSuccessfulSync() {
        this.lastSuccessfulSyncAt = Instant.now();
    }
}
