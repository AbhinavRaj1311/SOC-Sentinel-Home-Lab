package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.report.ReportDetailResponse;
import com.socsentinel.dto.report.ReportSummaryResponse;
import com.socsentinel.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Reports", description = "Incident report listing, details, and PDF export")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    @Operation(summary = "List incident reports with search and date filtering")
    public ResponseEntity<ApiResponse<PageResponse<ReportSummaryResponse>>> listReports(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "updatedAt")
        );
        return ResponseEntity.ok(ApiResponse.ok(reportService.listReports(search, from, to, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get structured incident report details")
    public ResponseEntity<ApiResponse<ReportDetailResponse>> getReport(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(reportService.getReportById(id)));
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "Export an incident report as a downloadable PDF")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        ReportDetailResponse detail = reportService.getReportById(id);
        byte[] pdfBytes = reportService.exportReportPdf(id);
        String filename = detail.incidentNumber() + "-report.pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
