package com.socsentinel.entity;

import com.socsentinel.entity.enums.Severity;
import jakarta.persistence.*;

@Entity
@Table(name = "detection_rules")
public class DetectionRule extends BaseTimestampedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_id", nullable = false, unique = true, length = 64)
    private String ruleId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private Severity severity;

    @Column(name = "category", nullable = false, length = 80)
    private String category;

    @Column(name = "detection_source", nullable = false, length = 80)
    private String detectionSource;

    @Column(name = "mitre_tactic", length = 100)
    private String mitreTactic;

    @Column(name = "mitre_technique", length = 64)
    private String mitreTechnique;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "scenario_reference", length = 120)
    private String scenarioReference;

    public DetectionRule() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDetectionSource() {
        return detectionSource;
    }

    public void setDetectionSource(String detectionSource) {
        this.detectionSource = detectionSource;
    }

    public String getMitreTactic() {
        return mitreTactic;
    }

    public void setMitreTactic(String mitreTactic) {
        this.mitreTactic = mitreTactic;
    }

    public String getMitreTechnique() {
        return mitreTechnique;
    }

    public void setMitreTechnique(String mitreTechnique) {
        this.mitreTechnique = mitreTechnique;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getScenarioReference() {
        return scenarioReference;
    }

    public void setScenarioReference(String scenarioReference) {
        this.scenarioReference = scenarioReference;
    }
}
