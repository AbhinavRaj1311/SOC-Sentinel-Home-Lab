package com.socsentinel.dto.endpoint;

import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.entity.enums.EndpointStatus;

import java.time.Instant;
import java.util.List;

public record EndpointDetailResponse(
        Long id,
        String agentId,
        String hostname,
        String operatingSystem,
        String osVersion,
        String ipAddress,
        EndpointStatus status,
        boolean monitoringEnabled,
        Instant lastKeepAlive,
        String dataSource,
        long alertCount,
        List<AlertSummaryResponse> recentAlerts,
        Instant createdAt,
        Instant updatedAt
) {
}
