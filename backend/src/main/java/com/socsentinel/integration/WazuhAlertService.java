package com.socsentinel.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.repository.DetectionRuleRepository;
import com.socsentinel.repository.EndpointRepository;
import com.socsentinel.repository.SecurityAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Normalizes and persists real Wazuh alert JSON records into MySQL with strict
 * deduplication by source_event_id. Never fabricates alerts when Wazuh is offline.
 */
@Service
public class WazuhAlertService {

    private final SecurityAlertRepository alertRepository;
    private final EndpointRepository endpointRepository;
    private final DetectionRuleRepository ruleRepository;
    private final ObjectMapper objectMapper;

    public WazuhAlertService(SecurityAlertRepository alertRepository,
                             EndpointRepository endpointRepository,
                             DetectionRuleRepository ruleRepository,
                             ObjectMapper objectMapper) {
        this.alertRepository = alertRepository;
        this.endpointRepository = endpointRepository;
        this.ruleRepository = ruleRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Optional<SecurityAlert> ingestWazuhAlertJson(String alertJson) throws Exception {
        JsonNode node = objectMapper.readTree(alertJson);
        String sourceEventId = node.path("id").asText("").trim();
        if (sourceEventId.isEmpty() || alertRepository.existsBySourceEventId(sourceEventId)) {
            return Optional.empty();
        }

        JsonNode ruleNode = node.path("rule");
        String ruleId = ruleNode.path("id").asText("").trim();
        int level = ruleNode.path("level").asInt(0);
        String description = ruleNode.path("description").asText("Wazuh Security Alert").trim();

        SecurityAlert alert = new SecurityAlert();
        alert.setSourceEventId(sourceEventId);
        alert.setRuleId(ruleId.isEmpty() ? null : ruleId);
        if (!ruleId.isEmpty()) {
            ruleRepository.findByRuleId(ruleId).ifPresent(alert::setDetectionRule);
        }
        alert.setTitle(description);
        alert.setDescription(node.path("full_log").asText(description));
        alert.setSeverity(mapWazuhLevel(level));
        alert.setDetectionSource("WAZUH");
        alert.setStatus(AlertStatus.NEW);
        alert.setSourceIp(textOrNull(node.path("data"), "srcip"));
        alert.setDestinationIp(textOrNull(node.path("data"), "dstip"));
        alert.setAffectedUser(textOrNull(node.path("data"), "dstuser"));
        alert.setRawEventLog(alertJson);

        String agentId = textOrNull(node.path("agent"), "id");
        String agentName = textOrNull(node.path("agent"), "name");
        alert.setAffectedHost(agentName);
        if (agentId != null) {
            endpointRepository.findByAgentId(agentId).ifPresent(alert::setEndpoint);
        }

        String ts = textOrNull(node, "timestamp");
        try {
            alert.setDetectedAt(ts != null ? Instant.parse(ts) : Instant.now());
        } catch (Exception ex) {
            alert.setDetectedAt(Instant.now());
        }

        return Optional.of(alertRepository.save(alert));
    }

    /**
     * Maps Wazuh rule severity levels (0-15+) to SOC Sentinel severities.
     */
    public static Severity mapWazuhLevel(int level) {
        if (level >= 12) return Severity.CRITICAL;
        if (level >= 8) return Severity.HIGH;
        if (level >= 5) return Severity.MEDIUM;
        if (level >= 2) return Severity.LOW;
        return Severity.INFO;
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull()) return null;
        String text = value.asText("").trim();
        return text.isEmpty() ? null : text;
    }
}
