package com.socsentinel.integration;

import java.time.Instant;

public record WazuhConnectionStatus(
        boolean enabled,
        String status,
        String apiUrl,
        String message,
        Instant lastCheckedAt,
        Instant lastSuccessfulSyncAt
) {
}
