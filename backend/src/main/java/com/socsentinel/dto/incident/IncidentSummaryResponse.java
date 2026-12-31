package com.socsentinel.dto.incident;

import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;

public record IncidentSummaryResponse(
        Long id,
        String incidentNumber,
        String title,
        Severity severity,
        Priority priority,
        IncidentStatus status,
        Long endpointId,
        String endpointHostname,
        Long assignedAnalystId,
        String assignedAnalystName,
        String escalatedToTier,
        int relatedAlertCount,
        Instant detectedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
