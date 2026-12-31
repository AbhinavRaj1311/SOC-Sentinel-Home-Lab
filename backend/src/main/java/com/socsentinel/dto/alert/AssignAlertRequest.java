package com.socsentinel.dto.alert;

import jakarta.validation.constraints.NotNull;

public record AssignAlertRequest(
        @NotNull(message = "Analyst user ID is required")
        Long analystId
) {
}
