package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.dashboard.AlertBreakdownResponse;
import com.socsentinel.dto.dashboard.AlertTrendPoint;
import com.socsentinel.dto.dashboard.DashboardSummaryResponse;
import com.socsentinel.dto.dashboard.RecentActivityResponse;
import com.socsentinel.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Dashboard", description = "Real-time SOC aggregation metrics backed by MySQL and Wazuh status")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get aggregate counts of alerts, incidents, endpoints, and Wazuh status")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getSummary()));
    }

    @GetMapping("/alerts-by-severity")
    @Operation(summary = "Get severity breakdown, incidents by status, top endpoints, and top categories")
    public ResponseEntity<ApiResponse<AlertBreakdownResponse>> getAlertsBreakdown() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getAlertsBreakdown()));
    }

    @GetMapping("/alert-trends")
    @Operation(summary = "Get daily alert trends over the requested number of days")
    public ResponseEntity<ApiResponse<List<AlertTrendPoint>>> getAlertTrends(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getAlertTrends(days)));
    }

    @GetMapping("/recent-activity")
    @Operation(summary = "Get latest alerts, incidents, endpoint updates, and analyst actions")
    public ResponseEntity<ApiResponse<RecentActivityResponse>> getRecentActivity() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getRecentActivity()));
    }
}
