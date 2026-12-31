package com.socsentinel.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.config.WazuhProperties;
import com.socsentinel.entity.Endpoint;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.repository.EndpointRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Synchronizes Wazuh agents into the local endpoints table for search,
 * dashboard metrics, and alert correlation.
 */
@Service
public class WazuhAgentService {

    private static final Logger log = LoggerFactory.getLogger(WazuhAgentService.class);

    private final WazuhProperties properties;
    private final WazuhApiClient apiClient;
    private final EndpointRepository endpointRepository;
    private final ObjectMapper objectMapper;

    public WazuhAgentService(WazuhProperties properties,
                             WazuhApiClient apiClient,
                             EndpointRepository endpointRepository,
                             ObjectMapper objectMapper) {
        this.properties = properties;
        this.apiClient = apiClient;
        this.endpointRepository = endpointRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public int syncAgents() {
        if (!properties.isEnabled()) {
            return 0;
        }
        try {
            String rawJson = apiClient.get("/agents?limit=500");
            return upsertAgentsFromJson(rawJson);
        } catch (Exception ex) {
            log.warn("Wazuh agent synchronization failed: {}", ex.getMessage());
            return 0;
        }
    }

    @Transactional
    public int upsertAgentsFromJson(String rawJson) throws Exception {
        JsonNode root = objectMapper.readTree(rawJson);
        JsonNode items = root.path("data").path("affected_items");
        if (!items.isArray()) {
            return 0;
        }

        List<Endpoint> toSave = new ArrayList<>();
        for (JsonNode node : items) {
            String agentId = node.path("id").asText("").trim();
            String hostname = node.path("name").asText("").trim();
            if (agentId.isEmpty() || hostname.isEmpty()) {
                continue;
            }

            Endpoint endpoint = endpointRepository.findByAgentId(agentId).orElseGet(Endpoint::new);
            endpoint.setAgentId(agentId);
            endpoint.setHostname(hostname);
            endpoint.setIpAddress(textOrNull(node, "ip"));
            endpoint.setOperatingSystem(textOrNull(node.path("os"), "name"));
            endpoint.setOsVersion(textOrNull(node.path("os"), "version"));
            endpoint.setStatus(mapStatus(node.path("status").asText("unknown")));
            endpoint.setDataSource("WAZUH");
            endpoint.setMonitoringEnabled(true);

            String keepAlive = textOrNull(node, "lastKeepAlive");
            if (keepAlive != null) {
                try {
                    endpoint.setLastKeepAlive(Instant.parse(keepAlive));
                } catch (Exception ignored) {
                    // Leave null if format differs across Wazuh versions.
                }
            }
            toSave.add(endpoint);
        }

        if (!toSave.isEmpty()) {
            endpointRepository.saveAll(toSave);
            apiClient.markSuccessfulSync();
        }
        return toSave.size();
    }

    public static EndpointStatus mapStatus(String wazuhStatus) {
        if (wazuhStatus == null) return EndpointStatus.UNKNOWN;
        return switch (wazuhStatus.trim().toLowerCase()) {
            case "active" -> EndpointStatus.ACTIVE;
            case "disconnected" -> EndpointStatus.DISCONNECTED;
            case "never_connected" -> EndpointStatus.NEVER_CONNECTED;
            default -> EndpointStatus.UNKNOWN;
        };
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) return null;
        String text = value.asText("").trim();
        return text.isEmpty() ? null : text;
    }
}
