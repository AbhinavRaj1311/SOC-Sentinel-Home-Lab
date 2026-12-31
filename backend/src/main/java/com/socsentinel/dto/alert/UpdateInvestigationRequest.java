package com.socsentinel.dto.alert;

import com.socsentinel.entity.enums.AlertClassification;
import com.socsentinel.entity.enums.AlertStatus;

import java.util.Map;

public record UpdateInvestigationRequest(
        Map<String, Boolean> checklistState,
        AlertClassification classification,
        AlertStatus status
) {
}
