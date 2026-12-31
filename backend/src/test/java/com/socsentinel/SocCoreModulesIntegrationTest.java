package com.socsentinel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.entity.Endpoint;
import com.socsentinel.entity.Role;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.entity.enums.RoleName;
import com.socsentinel.repository.EndpointRepository;
import com.socsentinel.repository.RoleRepository;
import com.socsentinel.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SocCoreModulesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private EndpointRepository endpointRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User l1User;
    private Endpoint testEndpoint;

    @BeforeEach
    void setup() {
        createUser("soc_admin", "Admin#2026!", RoleName.SUPER_ADMIN);
        l1User = createUser("soc_l1", "Analyst#2026!", RoleName.SOC_ANALYST_L1);
        createUser("soc_l3", "Lead#2026!", RoleName.SOC_ANALYST_L3);

        Endpoint ep = new Endpoint();
        ep.setAgentId("lab-001");
        ep.setHostname("WIN-LAB-01");
        ep.setOperatingSystem("Windows 11");
        ep.setIpAddress("192.168.10.15");
        ep.setStatus(EndpointStatus.ACTIVE);
        ep.setDataSource("LAB_TEST");
        testEndpoint = endpointRepository.save(ep);
    }

    private User createUser(String username, String password, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User u = new User();
        u.setUsername(username);
        u.setEmail(username + "@socsentinel.local");
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setFullName(username);
        u.setActive(true);
        u.setRoles(Set.of(role));
        return userRepository.save(u);
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    @DisplayName("Full SOC lifecycle: alert triage, 9-step investigation, incident escalation, RBAC close, and dashboard stats")
    void fullSocWorkflowAndDashboardAccuracy() throws Exception {
        String adminToken = login("soc_admin", "Admin#2026!");
        String l1Token = login("soc_l1", "Analyst#2026!");
        String l3Token = login("soc_l3", "Lead#2026!");

        // 1. Record alert (authorized L3/Admin) & verify duplicate prevention
        String alertJson = """
                {
                  "sourceEventId": "lab-evt-1001",
                  "ruleId": "100101",
                  "title": "Multiple Failed Windows Logon Attempts",
                  "description": "5 failed Event ID 4625 logons in 60 seconds",
                  "severity": "HIGH",
                  "sourceIp": "192.168.10.50",
                  "endpointId": %d,
                  "affectedUser": "labuser",
                  "detectionSource": "LAB_TEST",
                  "rawEventLog": "EventID=4625 TargetUserName=labuser IpAddress=192.168.10.50"
                }
                """.formatted(testEndpoint.getId());

        MvcResult createdAlert = mockMvc.perform(post("/api/v1/alerts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alertJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.ruleTitle").value("Multiple Failed Windows Logon Attempts"))
                .andReturn();

        Long alertId = objectMapper.readTree(createdAlert.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Duplicate sourceEventId -> 409 Conflict
        mockMvc.perform(post("/api/v1/alerts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alertJson))
                .andExpect(status().isConflict());

        // 2. L1 assigns, updates 9-step investigation, adds note & evidence
        mockMvc.perform(patch("/api/v1/alerts/" + alertId + "/assign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"analystId\":" + l1User.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/v1/alerts/" + alertId + "/investigation")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "checklistState": {"step1": true, "step2": true, "step3": true},
                                  "classification": "TRUE_POSITIVE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.classification").value("TRUE_POSITIVE"))
                .andExpect(jsonPath("$.data.checklistState.step2").value(true));

        mockMvc.perform(post("/api/v1/alerts/" + alertId + "/notes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Confirmed repeated failed attempts from lab scanner IP.\",\"noteType\":\"TRIAGE\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/alerts/" + alertId + "/evidence")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Security EVTX extract\",\"evidenceType\":\"EVENT_LOG\",\"referenceUri\":\"evtx://4625\"}"))
                .andExpect(status().isCreated());

        // 3. L1 creates incident from alert & escalates to L2
        MvcResult createdInc = mockMvc.perform(post("/api/v1/incidents")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Brute Force Attempt on WIN-LAB-01",
                                  "description": "Escalated from alert lab-evt-1001",
                                  "severity": "HIGH",
                                  "priority": "P2_HIGH",
                                  "alertIds": [%d]
                                }
                                """.formatted(alertId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.relatedAlerts[0].id").value(alertId))
                .andReturn();

        JsonNode incNode = objectMapper.readTree(createdInc.getResponse().getContentAsString());
        Long incidentId = incNode.path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/incidents/" + incidentId + "/escalate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetTier\":\"L2\",\"reason\":\"Requires firewall review\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ESCALATED"))
                .andExpect(jsonPath("$.data.escalatedToTier").value("L2"))
                .andExpect(jsonPath("$.data.assignments.length()").value(2));

        // 4. L1 CANNOT close incident (403); L3 closes incident (200)
        mockMvc.perform(post("/api/v1/incidents/" + incidentId + "/close")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resolutionSummary\":\"Attempted unauthorized closure\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/incidents/" + incidentId + "/close")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l3Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"resolutionSummary\":\"Source IP blocked and account password rotated.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        // Closed incident cannot be modified
        mockMvc.perform(patch("/api/v1/incidents/" + incidentId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l3Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Should Fail\"}"))
                .andExpect(status().isBadRequest());

        // 5. Dashboard reflects REAL database counts
        mockMvc.perform(get("/api/v1/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalAlerts").value(1))
                .andExpect(jsonPath("$.data.highAlerts").value(1))
                .andExpect(jsonPath("$.data.closedIncidents").value(1))
                .andExpect(jsonPath("$.data.activeEndpoints").value(1))
                .andExpect(jsonPath("$.data.wazuhStatus").value("DISABLED"));

        mockMvc.perform(get("/api/v1/dashboard/alerts-by-severity")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bySeverity.HIGH").value(1))
                .andExpect(jsonPath("$.data.topEndpoints[0].label").value("WIN-LAB-01"));

        mockMvc.perform(get("/api/v1/dashboard/alert-trends?days=7")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(7));

        // 6. Detection rules & endpoints & audit RBAC & honest Wazuh status
        mockMvc.perform(get("/api/v1/detection-rules")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(8));

        mockMvc.perform(get("/api/v1/endpoints/" + testEndpoint.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.alertCount").value(1));

        mockMvc.perform(get("/api/v1/audit-logs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/audit-logs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").isNumber());

        mockMvc.perform(get("/api/v1/wazuh/alerts")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.connectionStatus").value("DISABLED"))
                .andExpect(jsonPath("$.data.items.length()").value(0));
    }
}
