package com.socsentinel.entity;

import com.socsentinel.entity.enums.NoteTargetType;
import jakarta.persistence.*;

@Entity
@Table(name = "investigation_notes")
public class InvestigationNote extends BaseTimestampedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20)
    private NoteTargetType targetType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alert_id")
    private SecurityAlert alert;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private Incident incident;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "note_type", nullable = false, length = 40)
    private String noteType = "OBSERVATION";

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    public InvestigationNote() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NoteTargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(NoteTargetType targetType) {
        this.targetType = targetType;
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

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public String getNoteType() {
        return noteType;
    }

    public void setNoteType(String noteType) {
        this.noteType = noteType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
