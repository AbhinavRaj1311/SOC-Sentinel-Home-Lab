package com.socsentinel.service;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.report.ReportDetailResponse;
import com.socsentinel.dto.report.ReportSummaryResponse;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface ReportService {

    PageResponse<ReportSummaryResponse> listReports(String search, Instant from, Instant to, Pageable pageable);

    ReportDetailResponse getReportById(Long incidentId);

    byte[] exportReportPdf(Long incidentId);
}
