package com.socsentinel.dto.dashboard;

import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.audit.AuditLogResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.dto.incident.IncidentSummaryResponse;

import java.util.List;

public record RecentActivityResponse(
        List<AlertSummaryResponse> recentAlerts,
        List<IncidentSummaryResponse> recentIncidents,
        List<EndpointResponse> recentEndpoints,
        List<AuditLogResponse> recentAnalystActions
) {
}
