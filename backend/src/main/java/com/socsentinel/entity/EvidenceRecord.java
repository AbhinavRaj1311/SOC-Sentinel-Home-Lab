package com.socsentinel.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "evidence_records")
public class EvidenceRecord extends BaseTimestampedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_id")
    private SecurityAlert alert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by_id", nullable = false)
    private User submittedBy;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "evidence_type", nullable = false, length = 60)
    private String evidenceType;

    @Column(name = "reference_uri", length = 512)
    private String referenceUri;

    @Column(name = "sha256_hash", length = 64)
    private String sha256Hash;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (this.collectedAt == null) {
            this.collectedAt = Instant.now();
        }
    }

    public EvidenceRecord() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SecurityAlert getAlert() {
        return alert;
    }

    public void setAlert(SecurityAlert alert) {
        this.alert = alert;
    }

    public Incident getIncident() {
        return incident;
    }

    public void setIncident(Incident incident) {
        this.incident = incident;
    }

    public User getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(User submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getEvidenceType() {
        return evidenceType;
    }

    public void setEvidenceType(String evidenceType) {
        this.evidenceType = evidenceType;
    }

    public String getReferenceUri() {
        return referenceUri;
    }

    public void setReferenceUri(String referenceUri) {
        this.referenceUri = referenceUri;
    }

    public String getSha256Hash() {
        return sha256Hash;
    }

    public void setSha256Hash(String sha256Hash) {
        this.sha256Hash = sha256Hash;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCollectedAt() {
        return collectedAt;
    }

    public void setCollectedAt(Instant collectedAt) {
        this.collectedAt = collectedAt;
    }
}
