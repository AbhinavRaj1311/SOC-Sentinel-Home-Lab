package com.socsentinel.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.alert.*;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.entity.*;
import com.socsentinel.entity.enums.*;
import com.socsentinel.exception.BadRequestException;
import com.socsentinel.exception.ConflictException;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.*;
import com.socsentinel.security.CurrentUserProvider;
import com.socsentinel.service.AlertService;
import com.socsentinel.service.AuditLogService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class AlertServiceImpl implements AlertService {

    private final SecurityAlertRepository alertRepository;
    private final EndpointRepository endpointRepository;
    private final DetectionRuleRepository ruleRepository;
    private final UserRepository userRepository;
    private final InvestigationNoteRepository noteRepository;
    private final EvidenceRecordRepository evidenceRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public AlertServiceImpl(SecurityAlertRepository alertRepository,
                            EndpointRepository endpointRepository,
                            DetectionRuleRepository ruleRepository,
                            UserRepository userRepository,
                            InvestigationNoteRepository noteRepository,
                            EvidenceRecordRepository evidenceRepository,
                            CurrentUserProvider currentUserProvider,
                            AuditLogService auditLogService,
                            ObjectMapper objectMapper) {
        this.alertRepository = alertRepository;
        this.endpointRepository = endpointRepository;
        this.ruleRepository = ruleRepository;
        this.userRepository = userRepository;
        this.noteRepository = noteRepository;
        this.evidenceRepository = evidenceRepository;
        this.currentUserProvider = currentUserProvider;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlertSummaryResponse> listAlerts(String search,
                                                         Severity severity,
                                                         AlertStatus status,
                                                         Long endpointId,
                                                         String detectionSource,
                                                         Instant from,
                                                         Instant to,
                                                         Pageable pageable) {
        Specification<SecurityAlert> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("sourceEventId")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("ruleId"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("affectedHost"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("affectedUser"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("sourceIp"), "")), pattern)
                ));
            }
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (endpointId != null) {
                predicates.add(cb.equal(root.get("endpoint").get("id"), endpointId));
            }
            if (detectionSource != null && !detectionSource.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("detectionSource")), detectionSource.trim().toLowerCase()));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("detectedAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("detectedAt"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<AlertSummaryResponse> page = alertRepository.findAll(spec, pageable).map(SocMappers::toAlertSummary);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public AlertDetailResponse getAlertById(Long id) {
        return toDetailResponse(findAlert(id));
    }

    @Override
    @Transactional
    public AlertDetailResponse createAlert(CreateAlertRequest request, String clientIp) {
        String eventId = request.sourceEventId().trim();
        if (alertRepository.existsBySourceEventId(eventId)) {
            throw new ConflictException("Alert with sourceEventId already exists: " + eventId);
        }

        SecurityAlert alert = new SecurityAlert();
        alert.setSourceEventId(eventId);
        alert.setRuleId(request.ruleId() != null ? request.ruleId().trim() : null);
        if (alert.getRuleId() != null && !alert.getRuleId().isBlank()) {
            ruleRepository.findByRuleId(alert.getRuleId()).ifPresent(alert::setDetectionRule);
        }
        alert.setTitle(request.title().trim());
        alert.setDescription(request.description().trim());
        alert.setSeverity(request.severity());
        alert.setSourceIp(request.sourceIp());
        alert.setDestinationIp(request.destinationIp());
        if (request.endpointId() != null) {
            Endpoint endpoint = endpointRepository.findById(request.endpointId())
                    .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found: " + request.endpointId()));
            alert.setEndpoint(endpoint);
            alert.setAffectedHost(request.affectedHost() != null ? request.affectedHost() : endpoint.getHostname());
        } else {
            alert.setAffectedHost(request.affectedHost());
        }
        alert.setAffectedUser(request.affectedUser());
        alert.setDetectedAt(request.detectedAt() != null ? request.detectedAt() : Instant.now());
        alert.setDetectionSource(request.detectionSource().trim());
        alert.setStatus(AlertStatus.NEW);
        alert.setRawEventLog(request.rawEventLog());

        alert = alertRepository.save(alert);

        User actor = currentUserProvider.getCurrentUser();
        auditLogService.record(
                actor,
                actor.getUsername(),
                "ALERT_CREATED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("sourceEventId", eventId, "severity", alert.getSeverity().name())
        );
        return toDetailResponse(alert);
    }

    @Override
    @Transactional
    public AlertDetailResponse updateStatus(Long id, UpdateAlertStatusRequest request, String clientIp) {
        SecurityAlert alert = findAlert(id);
        AlertStatus previous = alert.getStatus();
        alert.setStatus(request.status());
        if (request.classification() != null) {
            alert.setClassification(request.classification());
        }
        alert = alertRepository.save(alert);

        User actor = currentUserProvider.getCurrentUser();
        auditLogService.record(
                actor,
                actor.getUsername(),
                "ALERT_STATUS_UPDATED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("from", previous.name(), "to", request.status().name())
        );
        return toDetailResponse(alert);
    }

    @Override
    @Transactional
    public AlertDetailResponse assignAlert(Long id, AssignAlertRequest request, String clientIp) {
        SecurityAlert alert = findAlert(id);
        User assignee = userRepository.findById(request.analystId())
                .orElseThrow(() -> new ResourceNotFoundException("Analyst not found: " + request.analystId()));
        if (!assignee.isActive()) {
            throw new BadRequestException("Cannot assign alert to a deactivated account.");
        }

        alert.setAssignedAnalyst(assignee);
        if (alert.getStatus() == AlertStatus.NEW) {
            alert.setStatus(AlertStatus.IN_PROGRESS);
        }
        alert = alertRepository.save(alert);

        User actor = currentUserProvider.getCurrentUser();
        auditLogService.record(
                actor,
                actor.getUsername(),
                "ALERT_ASSIGNED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("assignedTo", assignee.getUsername())
        );
        return toDetailResponse(alert);
    }

    @Override
    @Transactional
    public AlertDetailResponse updateInvestigation(Long id, UpdateInvestigationRequest request, String clientIp) {
        SecurityAlert alert = findAlert(id);
        if (request.checklistState() != null) {
            try {
                alert.setChecklistState(objectMapper.writeValueAsString(request.checklistState()));
            } catch (JsonProcessingException ex) {
                throw new BadRequestException("Unable to serialize investigation checklist.");
            }
        }
        if (request.classification() != null) {
            alert.setClassification(request.classification());
        }
        if (request.status() != null) {
            alert.setStatus(request.status());
        } else if (alert.getStatus() == AlertStatus.NEW || alert.getStatus() == AlertStatus.IN_PROGRESS) {
            alert.setStatus(AlertStatus.INVESTIGATING);
        }
        alert = alertRepository.save(alert);

        User actor = currentUserProvider.getCurrentUser();
        auditLogService.record(
                actor,
                actor.getUsername(),
                "ALERT_INVESTIGATION_UPDATED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("status", alert.getStatus().name())
        );
        return toDetailResponse(alert);
    }

    @Override
    @Transactional
    public NoteResponse addNote(Long alertId, NoteRequest request, String clientIp) {
        SecurityAlert alert = findAlert(alertId);
        User author = currentUserProvider.getCurrentUser();

        InvestigationNote note = new InvestigationNote();
        note.setTargetType(NoteTargetType.ALERT);
        note.setAlert(alert);
        note.setAuthor(author);
        note.setNoteType((request.noteType() != null && !request.noteType().isBlank())
                ? request.noteType().trim() : "OBSERVATION");
        note.setContent(request.content().trim());
        note = noteRepository.save(note);

        auditLogService.record(
                author,
                author.getUsername(),
                "ALERT_NOTE_ADDED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("noteId", note.getId())
        );
        return SocMappers.toNoteResponse(note);
    }

    @Override
    @Transactional
    public EvidenceResponse addEvidence(Long alertId, EvidenceRequest request, String clientIp) {
        SecurityAlert alert = findAlert(alertId);
        User submitter = currentUserProvider.getCurrentUser();

        EvidenceRecord record = new EvidenceRecord();
        record.setAlert(alert);
        record.setSubmittedBy(submitter);
        record.setTitle(request.title().trim());
        record.setEvidenceType(request.evidenceType().trim());
        record.setReferenceUri(request.referenceUri());
        record.setSha256Hash(request.sha256Hash());
        record.setDescription(request.description());
        record.setCollectedAt(request.collectedAt() != null ? request.collectedAt() : Instant.now());
        record = evidenceRepository.save(record);

        auditLogService.record(
                submitter,
                submitter.getUsername(),
                "ALERT_EVIDENCE_ADDED",
                "SECURITY_ALERT",
                String.valueOf(alert.getId()),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("evidenceId", record.getId(), "type", record.getEvidenceType())
        );
        return SocMappers.toEvidenceResponse(record);
    }

    private SecurityAlert findAlert(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Security alert not found with id: " + id));
    }

    private AlertDetailResponse toDetailResponse(SecurityAlert alert) {
        List<NoteResponse> notes = noteRepository.findByAlertIdOrderByCreatedAtAsc(alert.getId()).stream()
                .map(SocMappers::toNoteResponse)
                .toList();
        List<EvidenceResponse> evidence = evidenceRepository.findByAlertIdOrderByCollectedAtDesc(alert.getId()).stream()
                .map(SocMappers::toEvidenceResponse)
                .toList();

        Map<String, Boolean> checklist = parseChecklist(alert.getChecklistState());

        return new AlertDetailResponse(
                alert.getId(),
                alert.getSourceEventId(),
                alert.getRuleId(),
                alert.getDetectionRule() != null ? alert.getDetectionRule().getTitle() : null,
                alert.getDetectionRule() != null ? alert.getDetectionRule().getMitreTechnique() : null,
                alert.getTitle(),
                alert.getDescription(),
                alert.getSeverity(),
                alert.getSourceIp(),
                alert.getDestinationIp(),
                alert.getEndpoint() != null ? alert.getEndpoint().getId() : null,
                alert.getAffectedHost() != null
                        ? alert.getAffectedHost()
                        : (alert.getEndpoint() != null ? alert.getEndpoint().getHostname() : null),
                alert.getAffectedUser(),
                alert.getDetectedAt(),
                alert.getDetectionSource(),
                alert.getStatus(),
                alert.getClassification(),
                checklist,
                alert.getRawEventLog(),
                alert.getAssignedAnalyst() != null ? alert.getAssignedAnalyst().getId() : null,
                alert.getAssignedAnalyst() != null ? alert.getAssignedAnalyst().getFullName() : null,
                notes,
                evidence,
                alert.getCreatedAt(),
                alert.getUpdatedAt()
        );
    }

    private Map<String, Boolean> parseChecklist(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(rawJson, new TypeReference<LinkedHashMap<String, Boolean>>() {});
        } catch (JsonProcessingException ex) {
            return Map.of();
        }
    }
}
