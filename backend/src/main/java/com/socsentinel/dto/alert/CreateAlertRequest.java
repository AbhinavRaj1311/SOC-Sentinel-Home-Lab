package com.socsentinel.dto.alert;

import com.socsentinel.entity.enums.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateAlertRequest(
        @NotBlank(message = "Source event ID is required")
        @Size(max = 128)
        String sourceEventId,

        @Size(max = 64)
        String ruleId,

        @NotBlank(message = "Title is required")
        @Size(max = 255)
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 4000)
        String description,

        @NotNull(message = "Severity is required")
        Severity severity,

        @Size(max = 64)
        String sourceIp,

        @Size(max = 64)
        String destinationIp,

        Long endpointId,

        @Size(max = 128)
        String affectedHost,

        @Size(max = 128)
        String affectedUser,

        Instant detectedAt,

        @NotBlank(message = "Detection source is required")
        @Size(max = 80)
        String detectionSource,

        String rawEventLog
) {
}
