package com.socsentinel.dto.report;

import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.incident.IncidentDetailResponse.AssignmentHistoryResponse;
import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;
import java.util.List;

public record ReportDetailResponse(
        Long id,
        String incidentNumber,
        String title,
        String description,
        Severity severity,
        Priority priority,
        IncidentStatus status,
        String affectedEndpoint,
        String detectionSources,
        Instant detectedAt,
        String investigationFindings,
        String containmentActions,
        String resolutionSummary,
        String assignedAnalystName,
        String escalatedToTier,
        String closedByName,
        Instant closedAt,
        int relatedAlertCount,
        List<NoteResponse> notes,
        List<EvidenceResponse> evidence,
        List<AssignmentHistoryResponse> escalationHistory,
        Instant generatedAt
) {
}
