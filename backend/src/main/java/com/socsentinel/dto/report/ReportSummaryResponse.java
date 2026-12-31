package com.socsentinel.dto.report;

import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;

public record ReportSummaryResponse(
        Long id,
        String incidentNumber,
        String title,
        Severity severity,
        IncidentStatus status,
        String affectedEndpoint,
        String assignedAnalystName,
        Instant detectedAt,
        Instant closedAt,
        Instant updatedAt
) {
}
