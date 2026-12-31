package com.socsentinel.dto.rule;

import com.socsentinel.entity.enums.Severity;

import java.time.Instant;

public record DetectionRuleResponse(
        Long id,
        String ruleId,
        String title,
        String description,
        Severity severity,
        String category,
        String detectionSource,
        String mitreTactic,
        String mitreTechnique,
        boolean enabled,
        String scenarioReference,
        Instant updatedAt
) {
}
