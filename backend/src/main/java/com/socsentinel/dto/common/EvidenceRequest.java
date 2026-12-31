package com.socsentinel.dto.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record EvidenceRequest(
        @NotBlank(message = "Evidence title is required")
        @Size(max = 200)
        String title,

        @NotBlank(message = "Evidence type is required")
        @Size(max = 60)
        String evidenceType,

        @Size(max = 512)
        String referenceUri,

        @Size(max = 64)
        String sha256Hash,

        @Size(max = 2000)
        String description,

        Instant collectedAt
) {
}
