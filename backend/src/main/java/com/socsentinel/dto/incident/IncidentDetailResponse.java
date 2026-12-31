package com.socsentinel.dto.incident;

import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;
import java.util.List;

public record IncidentDetailResponse(
        Long id,
        String incidentNumber,
        String title,
        String description,
        Severity severity,
        Priority priority,
        IncidentStatus status,
        Long endpointId,
        String endpointHostname,
        Long assignedAnalystId,
        String assignedAnalystName,
        String createdByName,
        String escalatedToTier,
        Instant detectedAt,
        String investigationFindings,
        String containmentActions,
        String resolutionSummary,
        Instant closedAt,
        String closedByName,
        List<AlertSummaryResponse> relatedAlerts,
        List<NoteResponse> notes,
        List<EvidenceResponse> evidence,
        List<AssignmentHistoryResponse> assignments,
        Instant createdAt,
        Instant updatedAt
) {
    public record AssignmentHistoryResponse(
            Long id,
            String assignedByName,
            String assignedToName,
            String previousTier,
            String newTier,
            String reason,
            Instant assignedAt
    ) {}
}
