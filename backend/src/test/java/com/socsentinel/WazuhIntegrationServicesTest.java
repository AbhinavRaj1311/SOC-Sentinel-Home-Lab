package com.socsentinel;

import com.socsentinel.entity.Endpoint;
import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.integration.WazuhAgentService;
import com.socsentinel.integration.WazuhAlertService;
import com.socsentinel.integration.WazuhApiClient;
import com.socsentinel.integration.WazuhConnectionStatus;
import com.socsentinel.repository.EndpointRepository;
import com.socsentinel.repository.SecurityAlertRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WazuhIntegrationServicesTest {

    @Autowired
    private WazuhApiClient wazuhApiClient;

    @Autowired
    private WazuhAgentService wazuhAgentService;

    @Autowired
    private WazuhAlertService wazuhAlertService;

    @Autowired
    private EndpointRepository endpointRepository;

    @Autowired
    private SecurityAlertRepository alertRepository;

    @Test
    @DisplayName("WazuhApiClient reports DISABLED honestly when WAZUH_ENABLED=false")
    void reportsDisabledWhenOff() {
        WazuhConnectionStatus status = wazuhApiClient.getConnectionStatus();
        assertThat(status.enabled()).isFalse();
        assertThat(status.status()).isEqualTo("DISABLED");
        assertThat(wazuhAgentService.syncAgents()).isZero();
    }

    @Test
    @DisplayName("Maps Wazuh rule levels and agent statuses accurately")
    void mapsWazuhSeveritiesAndStatuses() {
        assertThat(WazuhAlertService.mapWazuhLevel(13)).isEqualTo(Severity.CRITICAL);
        assertThat(WazuhAlertService.mapWazuhLevel(10)).isEqualTo(Severity.HIGH);
        assertThat(WazuhAlertService.mapWazuhLevel(6)).isEqualTo(Severity.MEDIUM);
        assertThat(WazuhAlertService.mapWazuhLevel(3)).isEqualTo(Severity.LOW);
        assertThat(WazuhAlertService.mapWazuhLevel(0)).isEqualTo(Severity.INFO);

        assertThat(WazuhAgentService.mapStatus("active")).isEqualTo(EndpointStatus.ACTIVE);
        assertThat(WazuhAgentService.mapStatus("disconnected")).isEqualTo(EndpointStatus.DISCONNECTED);
        assertThat(WazuhAgentService.mapStatus("never_connected")).isEqualTo(EndpointStatus.NEVER_CONNECTED);
        assertThat(WazuhAgentService.mapStatus("other")).isEqualTo(EndpointStatus.UNKNOWN);
    }

    @Test
    @DisplayName("Upserts agents and deduplicates Wazuh alert JSON by sourceEventId")
    void upsertsAgentsAndDeduplicatesAlerts() throws Exception {
        String agentsPayload = """
                {
                  "data": {
                    "affected_items": [
                      {
                        "id": "001",
                        "name": "UBUNTU-SSH-01",
                        "ip": "10.0.0.15",
                        "status": "active",
                        "os": {"name": "Ubuntu", "version": "24.04"},
                        "lastKeepAlive": "2026-12-31T10:00:00Z"
                      }
                    ]
                  }
                }
                """;
        assertThat(wazuhAgentService.upsertAgentsFromJson(agentsPayload)).isEqualTo(1);
        Endpoint ep = endpointRepository.findByAgentId("001").orElseThrow();
        assertThat(ep.getHostname()).isEqualTo("UBUNTU-SSH-01");
        assertThat(ep.getStatus()).isEqualTo(EndpointStatus.ACTIVE);

        String alertPayload = """
                {
                  "id": "wz-evt-unit-9001",
                  "timestamp": "2026-12-31T10:05:00Z",
                  "rule": {"id": "100102", "level": 10, "description": "Repeated failed SSH logins"},
                  "agent": {"id": "001", "name": "UBUNTU-SSH-01"},
                  "data": {"srcip": "203.0.113.42", "dstuser": "root"},
                  "full_log": "Failed password for root from 203.0.113.42 port 55112 ssh2"
                }
                """;
        Optional<SecurityAlert> first = wazuhAlertService.ingestWazuhAlertJson(alertPayload);
        assertThat(first).isPresent();
        assertThat(first.get().getSeverity()).isEqualTo(Severity.HIGH);
        assertThat(first.get().getEndpoint()).isNotNull();
        assertThat(first.get().getDetectionRule()).isNotNull();

        // Second ingest with identical ID must be ignored (deduplicated)
        Optional<SecurityAlert> duplicate = wazuhAlertService.ingestWazuhAlertJson(alertPayload);
        assertThat(duplicate).isEmpty();
        assertThat(alertRepository.count()).isEqualTo(1);
    }
}
