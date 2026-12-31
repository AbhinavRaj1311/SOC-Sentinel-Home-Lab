package com.socsentinel.service;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.alert.*;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface AlertService {

    PageResponse<AlertSummaryResponse> listAlerts(
            String search,
            Severity severity,
            AlertStatus status,
            Long endpointId,
            String detectionSource,
            Instant from,
            Instant to,
            Pageable pageable
    );

    AlertDetailResponse getAlertById(Long id);

    AlertDetailResponse createAlert(CreateAlertRequest request, String clientIp);

    AlertDetailResponse updateStatus(Long id, UpdateAlertStatusRequest request, String clientIp);

    AlertDetailResponse assignAlert(Long id, AssignAlertRequest request, String clientIp);

    AlertDetailResponse updateInvestigation(Long id, UpdateInvestigationRequest request, String clientIp);

    NoteResponse addNote(Long alertId, NoteRequest request, String clientIp);

    EvidenceResponse addEvidence(Long alertId, EvidenceRequest request, String clientIp);
}
