package com.socsentinel.dto.common;

import java.time.Instant;

public record EvidenceResponse(
        Long id,
        Long alertId,
        Long incidentId,
        String submittedByUsername,
        String title,
        String evidenceType,
        String referenceUri,
        String sha256Hash,
        String description,
        Instant collectedAt,
        Instant createdAt
) {
}
