package com.socsentinel.service.impl;

import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.audit.AuditLogResponse;
import com.socsentinel.dto.dashboard.AlertBreakdownResponse;
import com.socsentinel.dto.dashboard.AlertBreakdownResponse.LabelCount;
import com.socsentinel.dto.dashboard.AlertTrendPoint;
import com.socsentinel.dto.dashboard.DashboardSummaryResponse;
import com.socsentinel.dto.dashboard.RecentActivityResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.dto.incident.IncidentSummaryResponse;
import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.integration.WazuhApiClient;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.*;
import com.socsentinel.service.DashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final SecurityAlertRepository alertRepository;
    private final IncidentRepository incidentRepository;
    private final EndpointRepository endpointRepository;
    private final AuditLogRepository auditLogRepository;
    private final WazuhApiClient wazuhApiClient;

    public DashboardServiceImpl(SecurityAlertRepository alertRepository,
                                IncidentRepository incidentRepository,
                                EndpointRepository endpointRepository,
                                AuditLogRepository auditLogRepository,
                                WazuhApiClient wazuhApiClient) {
        this.alertRepository = alertRepository;
        this.incidentRepository = incidentRepository;
        this.endpointRepository = endpointRepository;
        this.auditLogRepository = auditLogRepository;
        this.wazuhApiClient = wazuhApiClient;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        String wazuhStatus = wazuhApiClient.getConnectionStatus().status();
        return new DashboardSummaryResponse(
                alertRepository.count(),
                alertRepository.countBySeverity(Severity.CRITICAL),
                alertRepository.countBySeverity(Severity.HIGH),
                alertRepository.countBySeverity(Severity.MEDIUM),
                alertRepository.countBySeverity(Severity.LOW),
                alertRepository.countBySeverity(Severity.INFO),
                incidentRepository.countByStatus(IncidentStatus.OPEN),
                incidentRepository.countByStatus(IncidentStatus.INVESTIGATING),
                incidentRepository.countByStatus(IncidentStatus.ESCALATED),
                incidentRepository.countByStatus(IncidentStatus.CONTAINED),
                incidentRepository.countByStatus(IncidentStatus.RESOLVED),
                incidentRepository.countByStatus(IncidentStatus.CLOSED),
                endpointRepository.countByStatus(EndpointStatus.ACTIVE),
                endpointRepository.countByStatus(EndpointStatus.DISCONNECTED),
                endpointRepository.countByStatus(EndpointStatus.NEVER_CONNECTED),
                endpointRepository.countByStatus(EndpointStatus.UNKNOWN),
                wazuhStatus
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AlertBreakdownResponse getAlertsBreakdown() {
        Map<String, Long> bySeverity = new LinkedHashMap<>();
        for (Severity sev : Severity.values()) {
            bySeverity.put(sev.name(), alertRepository.countBySeverity(sev));
        }

        Map<String, Long> incidentsByStatus = new LinkedHashMap<>();
        for (IncidentStatus st : IncidentStatus.values()) {
            incidentsByStatus.put(st.name(), incidentRepository.countByStatus(st));
        }

        List<SecurityAlert> alerts = alertRepository.findAll();
        Map<String, Long> endpointCounts = new HashMap<>();
        Map<String, Long> categoryCounts = new HashMap<>();

        for (SecurityAlert alert : alerts) {
            String host = alert.getAffectedHost();
            if ((host == null || host.isBlank()) && alert.getEndpoint() != null) {
                host = alert.getEndpoint().getHostname();
            }
            if (host != null && !host.isBlank()) {
                endpointCounts.merge(host, 1L, Long::sum);
            }

            String category = alert.getDetectionRule() != null
                    ? alert.getDetectionRule().getCategory()
                    : alert.getDetectionSource();
            if (category != null && !category.isBlank()) {
                categoryCounts.merge(category, 1L, Long::sum);
            }
        }

        List<LabelCount> topEndpoints = endpointCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new LabelCount(e.getKey(), e.getValue()))
                .toList();

        List<LabelCount> topCategories = categoryCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new LabelCount(e.getKey(), e.getValue()))
                .toList();

        return new AlertBreakdownResponse(bySeverity, incidentsByStatus, topEndpoints, topCategories);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertTrendPoint> getAlertTrends(int days) {
        int clampedDays = Math.min(Math.max(days, 1), 90);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDate = today.minusDays(clampedDays - 1L);
        Instant startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        Map<LocalDate, long[]> buckets = new LinkedHashMap<>();
        for (int i = 0; i < clampedDays; i++) {
            buckets.put(startDate.plusDays(i), new long[5]); // total, crit, high, med, low
        }

        for (SecurityAlert alert : alertRepository.findAll()) {
            Instant ts = alert.getDetectedAt();
            if (ts == null || ts.isBefore(startInstant)) {
                continue;
            }
            LocalDate day = ts.atZone(ZoneOffset.UTC).toLocalDate();
            long[] counts = buckets.get(day);
            if (counts == null) {
                continue;
            }
            counts[0]++;
            switch (alert.getSeverity()) {
                case CRITICAL -> counts[1]++;
                case HIGH -> counts[2]++;
                case MEDIUM -> counts[3]++;
                case LOW -> counts[4]++;
                default -> {
                    // INFO counted in total only
                }
            }
        }

        List<AlertTrendPoint> result = new ArrayList<>();
        buckets.forEach((date, c) ->
                result.add(new AlertTrendPoint(date.toString(), c[0], c[1], c[2], c[3], c[4]))
        );
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public RecentActivityResponse getRecentActivity() {
        List<AlertSummaryResponse> recentAlerts = alertRepository
                .findAll(PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "detectedAt")))
                .map(SocMappers::toAlertSummary)
                .getContent();

        List<IncidentSummaryResponse> recentIncidents = incidentRepository
                .findAll(PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "updatedAt")))
                .map(SocMappers::toIncidentSummary)
                .getContent();

        List<EndpointResponse> recentEndpoints = endpointRepository
                .findAll(PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "updatedAt")))
                .map(ep -> SocMappers.toEndpointResponse(ep, alertRepository.countByEndpointId(ep.getId())))
                .getContent();

        List<AuditLogResponse> recentActions = auditLogRepository
                .findAll(PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(SocMappers::toAuditResponse)
                .getContent();

        return new RecentActivityResponse(recentAlerts, recentIncidents, recentEndpoints, recentActions);
    }
}
