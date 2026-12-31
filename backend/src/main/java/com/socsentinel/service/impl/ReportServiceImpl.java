package com.socsentinel.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.incident.IncidentDetailResponse.AssignmentHistoryResponse;
import com.socsentinel.dto.report.ReportDetailResponse;
import com.socsentinel.dto.report.ReportSummaryResponse;
import com.socsentinel.entity.Incident;
import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.EvidenceRecordRepository;
import com.socsentinel.repository.IncidentAssignmentRepository;
import com.socsentinel.repository.IncidentRepository;
import com.socsentinel.repository.InvestigationNoteRepository;
import com.socsentinel.service.ReportService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private final IncidentRepository incidentRepository;
    private final InvestigationNoteRepository noteRepository;
    private final EvidenceRecordRepository evidenceRepository;
    private final IncidentAssignmentRepository assignmentRepository;

    public ReportServiceImpl(IncidentRepository incidentRepository,
                             InvestigationNoteRepository noteRepository,
                             EvidenceRecordRepository evidenceRepository,
                             IncidentAssignmentRepository assignmentRepository) {
        this.incidentRepository = incidentRepository;
        this.noteRepository = noteRepository;
        this.evidenceRepository = evidenceRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReportSummaryResponse> listReports(String search, Instant from, Instant to, Pageable pageable) {
        Specification<Incident> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("incidentNumber")), pattern),
                        cb.like(cb.lower(root.get("title")), pattern)
                ));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("detectedAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("detectedAt"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<ReportSummaryResponse> page = incidentRepository.findAll(spec, pageable)
                .map(inc -> new ReportSummaryResponse(
                        inc.getId(),
                        inc.getIncidentNumber(),
                        inc.getTitle(),
                        inc.getSeverity(),
                        inc.getStatus(),
                        inc.getEndpoint() != null ? inc.getEndpoint().getHostname() : null,
                        inc.getAssignedAnalyst() != null ? inc.getAssignedAnalyst().getFullName() : null,
                        inc.getDetectedAt(),
                        inc.getClosedAt(),
                        inc.getUpdatedAt()
                ));
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDetailResponse getReportById(Long incidentId) {
        Incident inc = incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident report not found for id: " + incidentId));

        String sources = inc.getRelatedAlerts().stream()
                .map(SecurityAlert::getDetectionSource)
                .distinct()
                .collect(Collectors.joining(", "));
        if (sources.isBlank()) {
            sources = "Manual Entry";
        }

        List<NoteResponse> notes = noteRepository.findByIncidentIdOrderByCreatedAtAsc(inc.getId()).stream()
                .map(SocMappers::toNoteResponse)
                .toList();
        List<EvidenceResponse> evidence = evidenceRepository.findByIncidentIdOrderByCollectedAtDesc(inc.getId()).stream()
                .map(SocMappers::toEvidenceResponse)
                .toList();
        List<AssignmentHistoryResponse> history = assignmentRepository
                .findByIncidentIdOrderByAssignedAtDesc(inc.getId()).stream()
                .map(SocMappers::toAssignmentResponse)
                .toList();

        return new ReportDetailResponse(
                inc.getId(),
                inc.getIncidentNumber(),
                inc.getTitle(),
                inc.getDescription(),
                inc.getSeverity(),
                inc.getPriority(),
                inc.getStatus(),
                inc.getEndpoint() != null ? inc.getEndpoint().getHostname() : "N/A",
                sources,
                inc.getDetectedAt(),
                inc.getInvestigationFindings(),
                inc.getContainmentActions(),
                inc.getResolutionSummary(),
                inc.getAssignedAnalyst() != null ? inc.getAssignedAnalyst().getFullName() : "Unassigned",
                inc.getEscalatedToTier() != null ? inc.getEscalatedToTier() : "L1",
                inc.getClosedBy() != null ? inc.getClosedBy().getFullName() : null,
                inc.getClosedAt(),
                inc.getRelatedAlerts().size(),
                notes,
                evidence,
                history,
                Instant.now()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportReportPdf(Long incidentId) {
        ReportDetailResponse report = getReportById(incidentId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 42, 42, 42, 42);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(15, 23, 42));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(14, 116, 144));
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            doc.add(new Paragraph("SOC Sentinel — Incident Report", titleFont));
            doc.add(new Paragraph(report.incidentNumber() + "  |  Generated: " + report.generatedAt(), subtitleFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);
            meta.setSpacingAfter(12);
            addRow(meta, "Incident Title", report.title(), labelFont, bodyFont);
            addRow(meta, "Severity / Priority", report.severity() + " / " + report.priority(), labelFont, bodyFont);
            addRow(meta, "Status / Tier", report.status() + " / Tier " + report.escalatedToTier(), labelFont, bodyFont);
            addRow(meta, "Affected Endpoint", report.affectedEndpoint(), labelFont, bodyFont);
            addRow(meta, "Detection Source(s)", report.detectionSources(), labelFont, bodyFont);
            addRow(meta, "Detection Timestamp", String.valueOf(report.detectedAt()), labelFont, bodyFont);
            addRow(meta, "Assigned Analyst", report.assignedAnalystName(), labelFont, bodyFont);
            addRow(meta, "Related Alerts", String.valueOf(report.relatedAlertCount()), labelFont, bodyFont);
            if (report.closedAt() != null) {
                addRow(meta, "Closed", report.closedAt() + " by " + report.closedByName(), labelFont, bodyFont);
            }
            doc.add(meta);

            addSection(doc, "Incident Description", report.description(), headingFont, bodyFont);
            addSection(doc, "Investigation Findings", orDefault(report.investigationFindings(), "No findings recorded yet."), headingFont, bodyFont);
            addSection(doc, "Actions Performed / Containment", orDefault(report.containmentActions(), "No containment actions recorded."), headingFont, bodyFont);
            addSection(doc, "Resolution Summary", orDefault(report.resolutionSummary(), "Incident not yet resolved/closed."), headingFont, bodyFont);

            doc.add(new Paragraph("Evidence References", headingFont));
            if (report.evidence().isEmpty()) {
                doc.add(new Paragraph("No evidence records attached.", bodyFont));
            } else {
                for (EvidenceResponse ev : report.evidence()) {
                    doc.add(new Paragraph("• [" + ev.evidenceType() + "] " + ev.title()
                            + (ev.referenceUri() != null ? " (" + ev.referenceUri() + ")" : ""), bodyFont));
                }
            }
            doc.add(Chunk.NEWLINE);

            doc.add(new Paragraph("Escalation & Assignment History", headingFont));
            for (AssignmentHistoryResponse h : report.escalationHistory()) {
                String transition = (h.previousTier() != null ? h.previousTier() + " -> " + h.newTier() : "Created at " + h.newTier());
                doc.add(new Paragraph("• " + transition + " | " + orDefault(h.reason(), "") + " (" + h.assignedAt() + ")", bodyFont));
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate incident PDF report.", ex);
        }
    }

    private void addRow(PdfPTable table, String label, String value, Font labelFont, Font bodyFont) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, labelFont));
        c1.setBackgroundColor(new Color(241, 245, 249));
        c1.setPadding(6);
        PdfPCell c2 = new PdfPCell(new Phrase(value != null ? value : "—", bodyFont));
        c2.setPadding(6);
        table.addCell(c1);
        table.addCell(c2);
    }

    private void addSection(Document doc, String heading, String content, Font headingFont, Font bodyFont) throws DocumentException {
        doc.add(new Paragraph(heading, headingFont));
        Paragraph p = new Paragraph(content != null ? content : "—", bodyFont);
        p.setSpacingAfter(10);
        doc.add(p);
    }

    private String orDefault(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val;
    }
}
