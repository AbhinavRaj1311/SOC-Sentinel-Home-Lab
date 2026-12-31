package com.socsentinel.dto.alert;

import com.socsentinel.entity.enums.AlertClassification;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;

public record AlertSummaryResponse(
        Long id,
        String sourceEventId,
        String ruleId,
        String title,
        Severity severity,
        String sourceIp,
        String destinationIp,
        Long endpointId,
        String affectedHost,
        String affectedUser,
        Instant detectedAt,
        String detectionSource,
        AlertStatus status,
        AlertClassification classification,
        Long assignedAnalystId,
        String assignedAnalystName
) {
}
