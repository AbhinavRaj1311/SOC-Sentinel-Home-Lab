package com.socsentinel.dto.alert;

import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.entity.enums.AlertClassification;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record AlertDetailResponse(
        Long id,
        String sourceEventId,
        String ruleId,
        String ruleTitle,
        String mitreTechnique,
        String title,
        String description,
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
        Map<String, Boolean> checklistState,
        String rawEventLog,
        Long assignedAnalystId,
        String assignedAnalystName,
        List<NoteResponse> notes,
        List<EvidenceResponse> evidence,
        Instant createdAt,
        Instant updatedAt
) {
}
