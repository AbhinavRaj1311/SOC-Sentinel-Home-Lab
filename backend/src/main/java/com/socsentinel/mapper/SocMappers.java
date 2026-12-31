package com.socsentinel.mapper;

import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.audit.AuditLogResponse;
import com.socsentinel.dto.common.EvidenceResponse;
import com.socsentinel.dto.common.NoteResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.dto.incident.IncidentDetailResponse.AssignmentHistoryResponse;
import com.socsentinel.dto.incident.IncidentSummaryResponse;
import com.socsentinel.dto.rule.DetectionRuleResponse;
import com.socsentinel.entity.*;

public final class SocMappers {

    private SocMappers() {
    }

    public static AlertSummaryResponse toAlertSummary(SecurityAlert alert) {
        return new AlertSummaryResponse(
                alert.getId(),
                alert.getSourceEventId(),
                alert.getRuleId(),
                alert.getTitle(),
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
                alert.getAssignedAnalyst() != null ? alert.getAssignedAnalyst().getId() : null,
                alert.getAssignedAnalyst() != null ? alert.getAssignedAnalyst().getFullName() : null
        );
    }

    public static IncidentSummaryResponse toIncidentSummary(Incident incident) {
        return new IncidentSummaryResponse(
                incident.getId(),
                incident.getIncidentNumber(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getPriority(),
                incident.getStatus(),
                incident.getEndpoint() != null ? incident.getEndpoint().getId() : null,
                incident.getEndpoint() != null ? incident.getEndpoint().getHostname() : null,
                incident.getAssignedAnalyst() != null ? incident.getAssignedAnalyst().getId() : null,
                incident.getAssignedAnalyst() != null ? incident.getAssignedAnalyst().getFullName() : null,
                incident.getEscalatedToTier(),
                incident.getRelatedAlerts() != null ? incident.getRelatedAlerts().size() : 0,
                incident.getDetectedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()
        );
    }

    public static NoteResponse toNoteResponse(InvestigationNote note) {
        return new NoteResponse(
                note.getId(),
                note.getTargetType().name(),
                note.getAlert() != null ? note.getAlert().getId() : null,
                note.getIncident() != null ? note.getIncident().getId() : null,
                note.getAuthor().getUsername(),
                note.getAuthor().getFullName(),
                note.getNoteType(),
                note.getContent(),
                note.getCreatedAt()
        );
    }

    public static EvidenceResponse toEvidenceResponse(EvidenceRecord record) {
        return new EvidenceResponse(
                record.getId(),
                record.getAlert() != null ? record.getAlert().getId() : null,
                record.getIncident() != null ? record.getIncident().getId() : null,
                record.getSubmittedBy().getUsername(),
                record.getTitle(),
                record.getEvidenceType(),
                record.getReferenceUri(),
                record.getSha256Hash(),
                record.getDescription(),
                record.getCollectedAt(),
                record.getCreatedAt()
        );
    }

    public static AssignmentHistoryResponse toAssignmentResponse(IncidentAssignment assignment) {
        return new AssignmentHistoryResponse(
                assignment.getId(),
                assignment.getAssignedBy() != null ? assignment.getAssignedBy().getFullName() : null,
                assignment.getAssignedTo() != null ? assignment.getAssignedTo().getFullName() : null,
                assignment.getPreviousTier(),
                assignment.getNewTier(),
                assignment.getReason(),
                assignment.getAssignedAt()
        );
    }

    public static EndpointResponse toEndpointResponse(Endpoint endpoint, long alertCount) {
        return new EndpointResponse(
                endpoint.getId(),
                endpoint.getAgentId(),
                endpoint.getHostname(),
                endpoint.getOperatingSystem(),
                endpoint.getOsVersion(),
                endpoint.getIpAddress(),
                endpoint.getStatus(),
                endpoint.isMonitoringEnabled(),
                endpoint.getLastKeepAlive(),
                endpoint.getDataSource(),
                alertCount,
                endpoint.getUpdatedAt()
        );
    }

    public static DetectionRuleResponse toRuleResponse(DetectionRule rule) {
        return new DetectionRuleResponse(
                rule.getId(),
                rule.getRuleId(),
                rule.getTitle(),
                rule.getDescription(),
                rule.getSeverity(),
                rule.getCategory(),
                rule.getDetectionSource(),
                rule.getMitreTactic(),
                rule.getMitreTechnique(),
                rule.isEnabled(),
                rule.getScenarioReference(),
                rule.getUpdatedAt()
        );
    }

    public static AuditLogResponse toAuditResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getActorUsername(),
                log.getAction(),
                log.getTargetResource(),
                log.getTargetId(),
                log.getResult(),
                log.getIpAddress(),
                log.getMetadataJson(),
                log.getCreatedAt()
        );
    }
}
