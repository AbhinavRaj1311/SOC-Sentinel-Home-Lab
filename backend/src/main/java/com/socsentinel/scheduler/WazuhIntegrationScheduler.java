package com.socsentinel.scheduler;

import com.socsentinel.config.WazuhProperties;
import com.socsentinel.integration.WazuhAgentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Configurable polling scheduler for Wazuh agent synchronization.
 * Completely idle when WAZUH_ENABLED=false; never generates synthetic alerts.
 */
@Component
public class WazuhIntegrationScheduler {

    private static final Logger log = LoggerFactory.getLogger(WazuhIntegrationScheduler.class);

    private final WazuhProperties properties;
    private final WazuhAgentService agentService;

    public WazuhIntegrationScheduler(WazuhProperties properties, WazuhAgentService agentService) {
        this.properties = properties;
        this.agentService = agentService;
    }

    @Scheduled(fixedDelayString = "${soc.wazuh.poll-interval-ms:60000}", initialDelay = 15000)
    public void pollWazuhTelemetry() {
        if (!properties.isEnabled()) {
            return;
        }
        int synced = agentService.syncAgents();
        log.debug("Wazuh scheduled poll synchronized {} agent(s).", synced);
    }
}
