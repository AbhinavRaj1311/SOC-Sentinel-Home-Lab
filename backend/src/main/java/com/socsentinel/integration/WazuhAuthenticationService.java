package com.socsentinel.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.socsentinel.config.WazuhProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

/**
 * Handles server-side JWT authentication with the Wazuh Manager REST API
 * (POST /security/user/authenticate). Credentials never leave the backend.
 */
@Service
public class WazuhAuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(WazuhAuthenticationService.class);

    private final WazuhProperties properties;
    private volatile String cachedToken;
    private volatile Instant tokenExpiresAt;

    public WazuhAuthenticationService(WazuhProperties properties) {
        this.properties = properties;
    }

    public RestClient buildClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getConnectTimeoutMs());
        factory.setReadTimeout(properties.getReadTimeoutMs());
        return RestClient.builder()
                .baseUrl(properties.getApiUrl())
                .requestFactory(factory)
                .build();
    }

    public synchronized String getValidToken() {
        if (!properties.isEnabled()) {
            throw new IllegalStateException("Wazuh integration is disabled.");
        }
        if (cachedToken != null && tokenExpiresAt != null && tokenExpiresAt.isAfter(Instant.now().plusSeconds(30))) {
            return cachedToken;
        }
        return authenticate();
    }

    public synchronized void clearToken() {
        this.cachedToken = null;
        this.tokenExpiresAt = null;
    }

    private String authenticate() {
        if (properties.getUsername() == null || properties.getUsername().isBlank()
                || properties.getPassword() == null || properties.getPassword().isBlank()) {
            throw new IllegalStateException("WAZUH_API_USERNAME and WAZUH_API_PASSWORD must be configured.");
        }

        String rawCreds = properties.getUsername() + ":" + properties.getPassword();
        String basicAuth = "Basic " + Base64.getEncoder().encodeToString(rawCreds.getBytes(StandardCharsets.UTF_8));

        RestClient client = buildClient();
        JsonNode response = client.post()
                .uri("/security/user/authenticate")
                .header("Authorization", basicAuth)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(JsonNode.class);

        String token = (response != null) ? response.path("data").path("token").asText("") : "";
        if (token.isBlank()) {
            throw new IllegalStateException("Wazuh Manager returned an empty authentication token.");
        }

        this.cachedToken = token;
        // Wazuh default JWT TTL is 15 minutes; cache conservatively for 12 minutes.
        this.tokenExpiresAt = Instant.now().plusSeconds(720);
        log.debug("Acquired fresh Wazuh API token (expires in ~12m).");
        return token;
    }
}
