package com.socsentinel.dto.dashboard;

public record DashboardSummaryResponse(
        long totalAlerts,
        long criticalAlerts,
        long highAlerts,
        long mediumAlerts,
        long lowAlerts,
        long infoAlerts,
        long openIncidents,
        long investigatingIncidents,
        long escalatedIncidents,
        long containedIncidents,
        long resolvedIncidents,
        long closedIncidents,
        long activeEndpoints,
        long disconnectedEndpoints,
        long neverConnectedEndpoints,
        long unknownEndpoints,
        String wazuhStatus
) {
}
