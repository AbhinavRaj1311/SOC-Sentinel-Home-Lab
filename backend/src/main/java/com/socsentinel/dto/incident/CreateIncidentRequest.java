package com.socsentinel.dto.incident;

import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;

public record CreateIncidentRequest(
        @NotBlank(message = "Incident title is required")
        @Size(max = 255)
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 4000)
        String description,

        @NotNull(message = "Severity is required")
        Severity severity,

        @NotNull(message = "Priority is required")
        Priority priority,

        Long endpointId,
        Long assignedAnalystId,
        Instant detectedAt,
        Set<Long> alertIds
) {
}
