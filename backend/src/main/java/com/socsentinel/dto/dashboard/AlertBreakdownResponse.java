package com.socsentinel.dto.dashboard;

import java.util.List;
import java.util.Map;

public record AlertBreakdownResponse(
        Map<String, Long> bySeverity,
        Map<String, Long> incidentsByStatus,
        List<LabelCount> topEndpoints,
        List<LabelCount> topCategories
) {
    public record LabelCount(String label, long count) {}
}
