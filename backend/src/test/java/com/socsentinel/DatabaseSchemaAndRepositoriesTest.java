package com.socsentinel;

import com.socsentinel.entity.*;
import com.socsentinel.entity.enums.*;
import com.socsentinel.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DatabaseSchemaAndRepositoriesTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EndpointRepository endpointRepository;

    @Autowired
    private DetectionRuleRepository detectionRuleRepository;

    @Autowired
    private SecurityAlertRepository securityAlertRepository;

    @Autowired
    private IncidentRepository incidentRepository;

    @Autowired
    private IncidentAssignmentRepository incidentAssignmentRepository;

    @Autowired
    private InvestigationNoteRepository investigationNoteRepository;

    @Autowired
    private EvidenceRecordRepository evidenceRecordRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    @DisplayName("Flyway V2 seeds all 4 RBAC roles and 8 detection rule definitions with zero fake alerts")
    void flywaySeedVerification() {
        assertThat(roleRepository.findByName(RoleName.SUPER_ADMIN)).isPresent();
        assertThat(roleRepository.findByName(RoleName.SOC_ANALYST_L1)).isPresent();
        assertThat(roleRepository.findByName(RoleName.SOC_ANALYST_L2)).isPresent();
        assertThat(roleRepository.findByName(RoleName.SOC_ANALYST_L3)).isPresent();

        assertThat(detectionRuleRepository.count()).isEqualTo(8);
        assertThat(securityAlertRepository.count()).isZero();
        assertThat(incidentRepository.count()).isZero();
    }

    @Test
    @DisplayName("All 12 normalized tables support end-to-end persistence and relationships")
    void persistFullSocLifecycle() {
        Role l1Role = roleRepository.findByName(RoleName.SOC_ANALYST_L1).orElseThrow();

        User analyst = new User();
        analyst.setUsername("test_analyst");
        analyst.setEmail("test_analyst@socsentinel.local");
        analyst.setPasswordHash("$2a$10$examplehashfortestingonly");
        analyst.setFullName("Test Analyst");
        analyst.setRoles(Set.of(l1Role));
        analyst = userRepository.save(analyst);

        Endpoint endpoint = new Endpoint();
        endpoint.setAgentId("test-001");
        endpoint.setHostname("TEST-WIN-01");
        endpoint.setOperatingSystem("Windows 11");
        endpoint.setStatus(EndpointStatus.ACTIVE);
        endpoint = endpointRepository.save(endpoint);

        DetectionRule rule = detectionRuleRepository.findByRuleId("100101").orElseThrow();

        SecurityAlert alert = new SecurityAlert();
        alert.setSourceEventId("evt-unit-test-001");
        alert.setRuleId(rule.getRuleId());
        alert.setDetectionRule(rule);
        alert.setTitle("Test Failed Logons");
        alert.setDescription("Unit test persistence check");
        alert.setSeverity(Severity.HIGH);
        alert.setEndpoint(endpoint);
        alert.setAffectedHost(endpoint.getHostname());
        alert.setDetectedAt(Instant.now());
        alert.setDetectionSource("UNIT_TEST");
        alert.setStatus(AlertStatus.NEW);
        alert.setAssignedAnalyst(analyst);
        alert = securityAlertRepository.save(alert);

        Incident incident = new Incident();
        incident.setIncidentNumber("INC-TEST-0001");
        incident.setTitle("Test Incident");
        incident.setDescription("Linked to unit test alert");
        incident.setSeverity(Severity.HIGH);
        incident.setPriority(Priority.P2_HIGH);
        incident.setStatus(IncidentStatus.OPEN);
        incident.setEndpoint(endpoint);
        incident.setAssignedAnalyst(analyst);
        incident.setCreatedBy(analyst);
        incident.setDetectedAt(Instant.now());
        incident.setRelatedAlerts(Set.of(alert));
        incident = incidentRepository.save(incident);

        IncidentAssignment assignment = new IncidentAssignment();
        assignment.setIncident(incident);
        assignment.setAssignedBy(analyst);
        assignment.setAssignedTo(analyst);
        assignment.setPreviousTier("L1");
        assignment.setNewTier("L2");
        assignment.setReason("Persistence test");
        incidentAssignmentRepository.save(assignment);

        InvestigationNote note = new InvestigationNote();
        note.setTargetType(NoteTargetType.ALERT);
        note.setAlert(alert);
        note.setAuthor(analyst);
        note.setContent("Initial triage verification note");
        investigationNoteRepository.save(note);

        EvidenceRecord evidence = new EvidenceRecord();
        evidence.setAlert(alert);
        evidence.setIncident(incident);
        evidence.setSubmittedBy(analyst);
        evidence.setTitle("Test Log Reference");
        evidence.setEvidenceType("EVENT_LOG");
        evidence.setReferenceUri("evtx://test");
        evidenceRecordRepository.save(evidence);

        AuditLog audit = new AuditLog();
        audit.setActor(analyst);
        audit.setActorUsername(analyst.getUsername());
        audit.setAction("ALERT_TRIAGE");
        audit.setTargetResource("SECURITY_ALERT");
        audit.setTargetId(String.valueOf(alert.getId()));
        audit.setResult(AuditResult.SUCCESS);
        auditLogRepository.save(audit);

        assertThat(securityAlertRepository.existsBySourceEventId("evt-unit-test-001")).isTrue();
        assertThat(incidentAssignmentRepository.findByIncidentIdOrderByAssignedAtDesc(incident.getId())).hasSize(1);
        assertThat(investigationNoteRepository.findByAlertIdOrderByCreatedAtAsc(alert.getId())).hasSize(1);
        assertThat(evidenceRecordRepository.findByIncidentIdOrderByCollectedAtDesc(incident.getId())).hasSize(1);
        assertThat(auditLogRepository.count()).isEqualTo(1);
    }
}
