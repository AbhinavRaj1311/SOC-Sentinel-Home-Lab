package com.socsentinel.service.impl;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.common.EvidenceRequest;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteRequest;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.incident.*;
import com.socsentinel.dto.incident.IncidentDetailResponse.AssignmentHistoryResponse;
import com.socsentinel.entity.*;
import com.socsentinel.entity.enums.*;
import com.socsentinel.exception.BadRequestException;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.*;
import com.socsentinel.security.CurrentUserProvider;
import com.socsentinel.service.AuditLogService;
import com.socsentinel.service.IncidentService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.*;

@Service
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final SecurityAlertRepository alertRepository;
    private final EndpointRepository endpointRepository;
    private final UserRepository userRepository;
    private final IncidentAssignmentRepository assignmentRepository;
    private final InvestigationNoteRepository noteRepository;
    private final EvidenceRecordRepository evidenceRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuditLogService auditLogService;

    public IncidentServiceImpl(IncidentRepository incidentRepository,
                               SecurityAlertRepository alertRepository,
                               EndpointRepository endpointRepository,
                               UserRepository userRepository,
                               IncidentAssignmentRepository assignmentRepository,
                               InvestigationNoteRepository noteRepository,
                               EvidenceRecordRepository evidenceRepository,
                               CurrentUserProvider currentUserProvider,
                               AuditLogService auditLogService) {
        this.incidentRepository = incidentRepository;
        this.alertRepository = alertRepository;
        this.endpointRepository = endpointRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.noteRepository = noteRepository;
        this.evidenceRepository = evidenceRepository;
        this.currentUserProvider = currentUserProvider;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<IncidentSummaryResponse> listIncidents(String search,
                                                               IncidentStatus status,
                                                               Severity severity,
                                                               Priority priority,
                                                               Long assignedAnalystId,
                                                               Pageable pageable) {
        Specification<Incident> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("incidentNumber")), pattern),
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("priority"), priority));
            }
            if (assignedAnalystId != null) {
                predicates.add(cb.equal(root.get("assignedAnalyst").get("id"), assignedAnalystId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<IncidentSummaryResponse> page = incidentRepository.findAll(spec, pageable)
                .map(SocMappers::toIncidentSummary);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentDetailResponse getIncidentById(Long id) {
        return toDetailResponse(findIncident(id));
    }

    @Override
    @Transactional
    public IncidentDetailResponse createIncident(CreateIncidentRequest request, String clientIp) {
        User creator = currentUserProvider.getCurrentUser();

        Incident incident = new Incident();
        incident.setIncidentNumber(generateIncidentNumber());
        incident.setTitle(request.title().trim());
        incident.setDescription(request.description().trim());
        incident.setSeverity(request.severity());
        incident.setPriority(request.priority());
        incident.setStatus(IncidentStatus.OPEN);
        incident.setCreatedBy(creator);
        incident.setEscalatedToTier("L1");
        incident.setDetectedAt(request.detectedAt() != null ? request.detectedAt() : Instant.now());

        if (request.endpointId() != null) {
            Endpoint endpoint = endpointRepository.findById(request.endpointId())
                    .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found: " + request.endpointId()));
            incident.setEndpoint(endpoint);
        }

        User assignee = creator;
        if (request.assignedAnalystId() != null) {
            assignee = userRepository.findById(request.assignedAnalystId())
                    .orElseThrow(() -> new ResourceNotFoundException("Analyst not found: " + request.assignedAnalystId()));
            if (!assignee.isActive()) {
                throw new BadRequestException("Cannot assign incident to a deactivated account.");
            }
        }
        incident.setAssignedAnalyst(assignee);

        if (request.alertIds() != null && !request.alertIds().isEmpty()) {
            Set<SecurityAlert> alerts = new HashSet<>(alertRepository.findAllById(request.alertIds()));
            if (alerts.size() != request.alertIds().size()) {
                throw new BadRequestException("One or more referenced alert IDs do not exist.");
            }
            incident.setRelatedAlerts(alerts);
            if (incident.getEndpoint() == null) {
                alerts.stream()
                        .map(SecurityAlert::getEndpoint)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .ifPresent(incident::setEndpoint);
            }
        }

        incident = incidentRepository.save(incident);

        IncidentAssignment initialAssignment = new IncidentAssignment();
        initialAssignment.setIncident(incident);
        initialAssignment.setAssignedBy(creator);
        initialAssignment.setAssignedTo(assignee);
        initialAssignment.setPreviousTier(null);
        initialAssignment.setNewTier("L1");
        initialAssignment.setReason("Incident created");
        assignmentRepository.save(initialAssignment);

        auditLogService.record(
                creator,
                creator.getUsername(),
                "INCIDENT_CREATED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("severity", incident.getSeverity().name(), "priority", incident.getPriority().name())
        );

        return toDetailResponse(incident);
    }

    @Override
    @Transactional
    public IncidentDetailResponse updateIncident(Long id, UpdateIncidentRequest request, String clientIp) {
        Incident incident = findIncident(id);
        User actor = currentUserProvider.getCurrentUser();

        if (incident.getStatus() == IncidentStatus.CLOSED) {
            throw new BadRequestException("Closed incidents cannot be modified.");
        }

        if (request.status() == IncidentStatus.CLOSED) {
            throw new BadRequestException("Use POST /api/v1/incidents/{id}/close to close an incident with authorization.");
        }

        if (request.title() != null && !request.title().isBlank()) {
            incident.setTitle(request.title().trim());
        }
        if (request.description() != null && !request.description().isBlank()) {
            incident.setDescription(request.description().trim());
        }
        if (request.severity() != null) {
            incident.setSeverity(request.severity());
        }
        if (request.priority() != null) {
            incident.setPriority(request.priority());
        }
        if (request.status() != null) {
            incident.setStatus(request.status());
        }
        if (request.investigationFindings() != null) {
            incident.setInvestigationFindings(request.investigationFindings());
        }
        if (request.containmentActions() != null) {
            incident.setContainmentActions(request.containmentActions());
        }
        if (request.resolutionSummary() != null) {
            incident.setResolutionSummary(request.resolutionSummary());
        }
        if (request.assignedAnalystId() != null) {
            User assignee = userRepository.findById(request.assignedAnalystId())
                    .orElseThrow(() -> new ResourceNotFoundException("Analyst not found: " + request.assignedAnalystId()));
            if (!assignee.isActive()) {
                throw new BadRequestException("Cannot assign incident to a deactivated account.");
            }
            incident.setAssignedAnalyst(assignee);

            IncidentAssignment reassignment = new IncidentAssignment();
            reassignment.setIncident(incident);
            reassignment.setAssignedBy(actor);
            reassignment.setAssignedTo(assignee);
            reassignment.setPreviousTier(incident.getEscalatedToTier());
            reassignment.setNewTier(incident.getEscalatedToTier());
            reassignment.setReason("Incident reassigned");
            assignmentRepository.save(reassignment);
        }

        incident = incidentRepository.save(incident);

        auditLogService.record(
                actor,
                actor.getUsername(),
                "INCIDENT_UPDATED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("status", incident.getStatus().name())
        );
        return toDetailResponse(incident);
    }

    @Override
    @Transactional
    public IncidentDetailResponse escalateIncident(Long id, EscalateIncidentRequest request, String clientIp) {
        Incident incident = findIncident(id);
        if (incident.getStatus() == IncidentStatus.CLOSED) {
            throw new BadRequestException("Closed incidents cannot be escalated.");
        }

        User actor = currentUserProvider.getCurrentUser();
        String previousTier = incident.getEscalatedToTier();
        String targetTier = request.targetTier().trim().toUpperCase();

        incident.setEscalatedToTier(targetTier);
        incident.setStatus(IncidentStatus.ESCALATED);

        User targetAnalyst = incident.getAssignedAnalyst();
        if (request.assignToAnalystId() != null) {
            targetAnalyst = userRepository.findById(request.assignToAnalystId())
                    .orElseThrow(() -> new ResourceNotFoundException("Analyst not found: " + request.assignToAnalystId()));
            if (!targetAnalyst.isActive()) {
                throw new BadRequestException("Cannot escalate incident to a deactivated account.");
            }
            incident.setAssignedAnalyst(targetAnalyst);
        }

        incident = incidentRepository.save(incident);

        // Escalate linked alerts as well
        for (SecurityAlert alert : incident.getRelatedAlerts()) {
            if (alert.getStatus() != AlertStatus.RESOLVED && alert.getStatus() != AlertStatus.FALSE_POSITIVE) {
                alert.setStatus(AlertStatus.ESCALATED);
                alertRepository.save(alert);
            }
        }

        IncidentAssignment assignment = new IncidentAssignment();
        assignment.setIncident(incident);
        assignment.setAssignedBy(actor);
        assignment.setAssignedTo(targetAnalyst);
        assignment.setPreviousTier(previousTier);
        assignment.setNewTier(targetTier);
        assignment.setReason(request.reason().trim());
        assignmentRepository.save(assignment);

        auditLogService.record(
                actor,
                actor.getUsername(),
                "INCIDENT_ESCALATED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("fromTier", String.valueOf(previousTier), "toTier", targetTier)
        );
        return toDetailResponse(incident);
    }

    @Override
    @Transactional
    public IncidentDetailResponse closeIncident(Long id, CloseIncidentRequest request, String clientIp) {
        Incident incident = findIncident(id);
        if (incident.getStatus() == IncidentStatus.CLOSED) {
            throw new BadRequestException("Incident is already closed.");
        }

        User closer = currentUserProvider.getCurrentUser();
        incident.setStatus(IncidentStatus.CLOSED);
        incident.setResolutionSummary(request.resolutionSummary().trim());
        incident.setClosedAt(Instant.now());
        incident.setClosedBy(closer);
        incident = incidentRepository.save(incident);

        auditLogService.record(
                closer,
                closer.getUsername(),
                "INCIDENT_CLOSED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("closedBy", closer.getUsername())
        );
        return toDetailResponse(incident);
    }

    @Override
    @Transactional
    public NoteResponse addNote(Long incidentId, NoteRequest request, String clientIp) {
        Incident incident = findIncident(incidentId);
        User author = currentUserProvider.getCurrentUser();

        InvestigationNote note = new InvestigationNote();
        note.setTargetType(NoteTargetType.INCIDENT);
        note.setIncident(incident);
        note.setAuthor(author);
        note.setNoteType((request.noteType() != null && !request.noteType().isBlank())
                ? request.noteType().trim() : "OBSERVATION");
        note.setContent(request.content().trim());
        note = noteRepository.save(note);

        auditLogService.record(
                author,
                author.getUsername(),
                "INCIDENT_NOTE_ADDED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("noteId", note.getId())
        );
        return SocMappers.toNoteResponse(note);
    }

    @Override
    @Transactional
    public EvidenceResponse addEvidence(Long incidentId, EvidenceRequest request, String clientIp) {
        Incident incident = findIncident(incidentId);
        User submitter = currentUserProvider.getCurrentUser();

        EvidenceRecord record = new EvidenceRecord();
        record.setIncident(incident);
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
                "INCIDENT_EVIDENCE_ADDED",
                "INCIDENT",
                incident.getIncidentNumber(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("evidenceId", record.getId(), "type", record.getEvidenceType())
        );
        return SocMappers.toEvidenceResponse(record);
    }

    private Incident findIncident(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found with id: " + id));
    }

    private String generateIncidentNumber() {
        long nextSeq = incidentRepository.count() + 1;
        String candidate = String.format("INC-%d-%04d", Year.now().getValue(), nextSeq);
        while (incidentRepository.existsByIncidentNumber(candidate)) {
            nextSeq++;
            candidate = String.format("INC-%d-%04d", Year.now().getValue(), nextSeq);
        }
        return candidate;
    }

    private IncidentDetailResponse toDetailResponse(Incident incident) {
        List<AlertSummaryResponse> alerts = incident.getRelatedAlerts().stream()
                .map(SocMappers::toAlertSummary)
                .toList();
        List<NoteResponse> notes = noteRepository.findByIncidentIdOrderByCreatedAtAsc(incident.getId()).stream()
                .map(SocMappers::toNoteResponse)
                .toList();
        List<EvidenceResponse> evidence = evidenceRepository.findByIncidentIdOrderByCollectedAtDesc(incident.getId()).stream()
                .map(SocMappers::toEvidenceResponse)
                .toList();
        List<AssignmentHistoryResponse> assignments = assignmentRepository
                .findByIncidentIdOrderByAssignedAtDesc(incident.getId()).stream()
                .map(SocMappers::toAssignmentResponse)
                .toList();

        return new IncidentDetailResponse(
                incident.getId(),
                incident.getIncidentNumber(),
                incident.getTitle(),
                incident.getDescription(),
                incident.getSeverity(),
                incident.getPriority(),
                incident.getStatus(),
                incident.getEndpoint() != null ? incident.getEndpoint().getId() : null,
                incident.getEndpoint() != null ? incident.getEndpoint().getHostname() : null,
                incident.getAssignedAnalyst() != null ? incident.getAssignedAnalyst().getId() : null,
                incident.getAssignedAnalyst() != null ? incident.getAssignedAnalyst().getFullName() : null,
                incident.getCreatedBy() != null ? incident.getCreatedBy().getFullName() : null,
                incident.getEscalatedToTier(),
                incident.getDetectedAt(),
                incident.getInvestigationFindings(),
                incident.getContainmentActions(),
                incident.getResolutionSummary(),
                incident.getClosedAt(),
                incident.getClosedBy() != null ? incident.getClosedBy().getFullName() : null,
                alerts,
                notes,
                evidence,
                assignments,
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }
}
