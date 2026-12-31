package com.socsentinel.service;

import com.socsentinel.dto.dashboard.AlertBreakdownResponse;
import com.socsentinel.dto.dashboard.AlertTrendPoint;
import com.socsentinel.dto.dashboard.DashboardSummaryResponse;
import com.socsentinel.dto.dashboard.RecentActivityResponse;

import java.util.List;

public interface DashboardService {

    DashboardSummaryResponse getSummary();

    AlertBreakdownResponse getAlertsBreakdown();

    List<AlertTrendPoint> getAlertTrends(int days);

    RecentActivityResponse getRecentActivity();
}
