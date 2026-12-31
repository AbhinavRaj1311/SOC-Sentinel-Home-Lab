package com.socsentinel.dto.audit;

import com.socsentinel.entity.enums.AuditResult;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        String actorUsername,
        String action,
        String targetResource,
        String targetId,
        AuditResult result,
        String ipAddress,
        String metadataJson,
        Instant createdAt
) {
}
