package com.socsentinel.dto.rule;

import com.socsentinel.entity.enums.Severity;
import jakarta.validation.constraints.Size;

public record UpdateDetectionRuleRequest(
        @Size(max = 200)
        String title,
        @Size(max = 2000)
        String description,
        Severity severity,
        Boolean enabled
) {
}
