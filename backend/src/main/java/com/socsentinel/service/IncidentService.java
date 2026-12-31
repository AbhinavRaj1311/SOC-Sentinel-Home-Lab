package com.socsentinel.service;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.incident.*;
import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;
import org.springframework.data.domain.Pageable;

public interface IncidentService {

    PageResponse<IncidentSummaryResponse> listIncidents(
            String search,
            IncidentStatus status,
            Severity severity,
            Priority priority,
            Long assignedAnalystId,
            Pageable pageable
    );

    IncidentDetailResponse getIncidentById(Long id);

    IncidentDetailResponse createIncident(CreateIncidentRequest request, String clientIp);

    IncidentDetailResponse updateIncident(Long id, UpdateIncidentRequest request, String clientIp);

    IncidentDetailResponse escalateIncident(Long id, EscalateIncidentRequest request, String clientIp);

    IncidentDetailResponse closeIncident(Long id, CloseIncidentRequest request, String clientIp);

    NoteResponse addNote(Long incidentId, NoteRequest request, String clientIp);

    EvidenceResponse addEvidence(Long incidentId, EvidenceRequest request, String clientIp);
}
