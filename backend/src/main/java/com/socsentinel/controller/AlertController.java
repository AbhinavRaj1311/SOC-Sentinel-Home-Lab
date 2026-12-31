package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.alert.*;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.service.AlertService;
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

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/alerts")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Security Alerts", description = "Alert search, triage, assignment, investigation workflow, notes, and evidence")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate security alerts")
    public ResponseEntity<ApiResponse<PageResponse<AlertSummaryResponse>>> listAlerts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) Long endpointId,
            @RequestParam(required = false) String detectionSource,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "detectedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), sort);
        return ResponseEntity.ok(ApiResponse.ok(
                alertService.listAlerts(search, severity, status, endpointId, detectionSource, from, to, pageable)
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full alert details including notes, evidence, and 9-step investigation checklist")
    public ResponseEntity<ApiResponse<AlertDetailResponse>> getAlert(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(alertService.getAlertById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
    @Operation(summary = "Ingest an authorized security event record (deduplicated by sourceEventId)")
    public ResponseEntity<ApiResponse<AlertDetailResponse>> createAlert(
            @Valid @RequestBody CreateAlertRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Alert recorded", alertService.createAlert(request, clientIp(httpRequest))));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update alert status and optional classification")
    public ResponseEntity<ApiResponse<AlertDetailResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAlertStatusRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Alert status updated", alertService.updateStatus(id, request, clientIp(httpRequest))
        ));
    }

    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign alert to an active analyst")
    public ResponseEntity<ApiResponse<AlertDetailResponse>> assignAlert(
            @PathVariable Long id,
            @Valid @RequestBody AssignAlertRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Alert assigned", alertService.assignAlert(id, request, clientIp(httpRequest))
        ));
    }

    @PatchMapping("/{id}/investigation")
    @Operation(summary = "Save SOC L1 9-step investigation checklist and classification")
    public ResponseEntity<ApiResponse<AlertDetailResponse>> updateInvestigation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInvestigationRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Investigation saved", alertService.updateInvestigation(id, request, clientIp(httpRequest))
        ));
    }

    @PostMapping("/{id}/notes")
    @Operation(summary = "Add an investigation note to an alert")
    public ResponseEntity<ApiResponse<NoteResponse>> addNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Note added", alertService.addNote(id, request, clientIp(httpRequest))));
    }

    @PostMapping("/{id}/evidence")
    @Operation(summary = "Attach an evidence reference to an alert")
    public ResponseEntity<ApiResponse<EvidenceResponse>> addEvidence(
            @PathVariable Long id,
            @Valid @RequestBody EvidenceRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Evidence added", alertService.addEvidence(id, request, clientIp(httpRequest))));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
