package com.socsentinel.entity;

import com.socsentinel.entity.enums.AlertClassification;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "security_alerts")
public class SecurityAlert extends BaseTimestampedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_event_id", nullable = false, unique = true, length = 128)
    private String sourceEventId;

    @Column(name = "rule_id", length = 64)
    private String ruleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "detection_rule_id")
    private DetectionRule detectionRule;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private Severity severity;

    @Column(name = "source_ip", length = 64)
    private String sourceIp;

    @Column(name = "destination_ip", length = 64)
    private String destinationIp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "endpoint_id")
    private Endpoint endpoint;

    @Column(name = "affected_host", length = 128)
    private String affectedHost;

    @Column(name = "affected_user", length = 128)
    private String affectedUser;

    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;

    @Column(name = "detection_source", nullable = false, length = 80)
    private String detectionSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private AlertStatus status = AlertStatus.NEW;

    @Enumerated(EnumType.STRING)
    @Column(name = "classification", length = 32)
    private AlertClassification classification;

    @Column(name = "checklist_state", columnDefinition = "TEXT")
    private String checklistState;

    @Column(name = "raw_event_log", columnDefinition = "LONGTEXT")
    private String rawEventLog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_analyst_id")
    private User assignedAnalyst;

    public SecurityAlert() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSourceEventId() {
        return sourceEventId;
    }

    public void setSourceEventId(String sourceEventId) {
        this.sourceEventId = sourceEventId;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public DetectionRule getDetectionRule() {
        return detectionRule;
    }

    public void setDetectionRule(DetectionRule detectionRule) {
        this.detectionRule = detectionRule;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Severity getSeverity() {
        return severity;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public String getSourceIp() {
        return sourceIp;
    }

    public void setSourceIp(String sourceIp) {
        this.sourceIp = sourceIp;
    }

    public String getDestinationIp() {
        return destinationIp;
    }

    public void setDestinationIp(String destinationIp) {
        this.destinationIp = destinationIp;
    }

    public Endpoint getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(Endpoint endpoint) {
        this.endpoint = endpoint;
    }

    public String getAffectedHost() {
        return affectedHost;
    }

    public void setAffectedHost(String affectedHost) {
        this.affectedHost = affectedHost;
    }

    public String getAffectedUser() {
        return affectedUser;
    }

    public void setAffectedUser(String affectedUser) {
        this.affectedUser = affectedUser;
    }

    public Instant getDetectedAt() {
        return detectedAt;
    }

    public void setDetectedAt(Instant detectedAt) {
        this.detectedAt = detectedAt;
    }

    public String getDetectionSource() {
        return detectionSource;
    }

    public void setDetectionSource(String detectionSource) {
        this.detectionSource = detectionSource;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public AlertClassification getClassification() {
        return classification;
    }

    public void setClassification(AlertClassification classification) {
        this.classification = classification;
    }

    public String getChecklistState() {
        return checklistState;
    }

    public void setChecklistState(String checklistState) {
        this.checklistState = checklistState;
    }

    public String getRawEventLog() {
        return rawEventLog;
    }

    public void setRawEventLog(String rawEventLog) {
        this.rawEventLog = rawEventLog;
    }

    public User getAssignedAnalyst() {
        return assignedAnalyst;
    }

    public void setAssignedAnalyst(User assignedAnalyst) {
        this.assignedAnalyst = assignedAnalyst;
    }
}
