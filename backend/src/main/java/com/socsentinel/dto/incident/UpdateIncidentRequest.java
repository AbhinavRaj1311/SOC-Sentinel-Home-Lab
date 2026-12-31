package com.socsentinel.dto.incident;

import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;
import jakarta.validation.constraints.Size;

public record UpdateIncidentRequest(
        @Size(max = 255)
        String title,
        @Size(max = 4000)
        String description,
        Severity severity,
        Priority priority,
        IncidentStatus status,
        Long assignedAnalystId,
        @Size(max = 10000)
        String investigationFindings,
        @Size(max = 4000)
        String containmentActions,
        @Size(max = 4000)
        String resolutionSummary
) {
}
