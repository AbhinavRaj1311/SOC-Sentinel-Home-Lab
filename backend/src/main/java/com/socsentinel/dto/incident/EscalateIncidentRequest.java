package com.socsentinel.dto.incident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EscalateIncidentRequest(
        @NotBlank(message = "Target tier is required (e.g. L2 or L3)")
        @Size(max = 32)
        String targetTier,

        Long assignToAnalystId,

        @NotBlank(message = "Escalation reason is required")
        @Size(max = 2000)
        String reason
) {
}
