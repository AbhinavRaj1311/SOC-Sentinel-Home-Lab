package com.socsentinel.dto.endpoint;

import com.socsentinel.entity.enums.EndpointStatus;

import java.time.Instant;

public record EndpointResponse(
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
        Instant updatedAt
) {
}
