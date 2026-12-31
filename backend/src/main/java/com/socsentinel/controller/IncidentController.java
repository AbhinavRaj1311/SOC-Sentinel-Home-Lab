package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.incident.*;
import com.socsentinel.entity.enums.IncidentStatus;
import com.socsentinel.entity.enums.Priority;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/incidents")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Incidents", description = "Incident creation, triage, escalation, notes, evidence, and closure")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate incidents")
    public ResponseEntity<ApiResponse<PageResponse<IncidentSummaryResponse>>> listIncidents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Long assignedAnalystId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), sort);
        return ResponseEntity.ok(ApiResponse.ok(
                incidentService.listIncidents(search, status, severity, priority, assignedAnalystId, pageable)
        ));
    }

    @PostMapping
    @Operation(summary = "Create an incident manually or from linked alert IDs")
    public ResponseEntity<ApiResponse<IncidentDetailResponse>> createIncident(
            @Valid @RequestBody CreateIncidentRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Incident created", incidentService.createIncident(request, clientIp(httpRequest))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full incident details, linked alerts, notes, evidence, and assignment history")
    public ResponseEntity<ApiResponse<IncidentDetailResponse>> getIncident(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(incidentService.getIncidentById(id)));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update incident details, findings, containment actions, or assignee")
    public ResponseEntity<ApiResponse<IncidentDetailResponse>> updateIncident(
            @PathVariable Long id,
            @Valid @RequestBody UpdateIncidentRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incident updated", incidentService.updateIncident(id, request, clientIp(httpRequest))
        ));
    }

    @PostMapping("/{id}/escalate")
    @Operation(summary = "Escalate an incident to L2/L3 and record escalation history")
    public ResponseEntity<ApiResponse<IncidentDetailResponse>> escalateIncident(
            @PathVariable Long id,
            @Valid @RequestBody EscalateIncidentRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incident escalated", incidentService.escalateIncident(id, request, clientIp(httpRequest))
        ));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L3')")
    @Operation(summary = "Close an incident with resolution summary (SOC_ANALYST_L3 or SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<IncidentDetailResponse>> closeIncident(
            @PathVariable Long id,
            @Valid @RequestBody CloseIncidentRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incident closed", incidentService.closeIncident(id, request, clientIp(httpRequest))
        ));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add an investigation note to an incident")
    public ResponseEntity<ApiResponse<NoteResponse>> addNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Note added", incidentService.addNote(id, request, clientIp(httpRequest))));
    }

    @PostMapping("/{id}/evidence")
    @Operation(summary = "Attach an evidence reference to an incident")
    public ResponseEntity<ApiResponse<EvidenceResponse>> addEvidence(
            @PathVariable Long id,
            @Valid @RequestBody EvidenceRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Evidence added", incidentService.addEvidence(id, request, clientIp(httpRequest))));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
