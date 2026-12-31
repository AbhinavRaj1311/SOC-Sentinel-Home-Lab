package com.socsentinel.dto.common;

import java.time.Instant;

public record NoteResponse(
        Long id,
        String targetType,
        Long alertId,
        Long incidentId,
        String authorUsername,
        String authorFullName,
        String noteType,
        String content,
        Instant createdAt
) {
}
