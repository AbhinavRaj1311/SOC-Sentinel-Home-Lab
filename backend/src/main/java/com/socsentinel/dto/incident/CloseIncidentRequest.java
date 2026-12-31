package com.socsentinel.dto.incident;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CloseIncidentRequest(
        @NotBlank(message = "Resolution summary is required to close an incident")
        @Size(max = 4000)
        String resolutionSummary
) {
}
