package com.socsentinel.dto.alert;

import com.socsentinel.entity.enums.AlertClassification;
import com.socsentinel.entity.enums.AlertStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAlertStatusRequest(
        @NotNull(message = "Status is required")
        AlertStatus status,
        AlertClassification classification
) {
}
