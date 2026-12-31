package com.socsentinel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.entity.AuditLog;
import com.socsentinel.entity.Role;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.RoleName;
import com.socsentinel.repository.AuditLogRepository;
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

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthAndRbacIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setupUsers() {
        Role adminRole = roleRepository.findByName(RoleName.SUPER_ADMIN).orElseThrow();
        Role l1Role = roleRepository.findByName(RoleName.SOC_ANALYST_L1).orElseThrow();

        User admin = new User();
        admin.setUsername("admin_test");
        admin.setEmail("admin_test@socsentinel.local");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass#2026"));
        admin.setFullName("Admin Test User");
        admin.setActive(true);
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);

        User l1 = new User();
        l1.setUsername("l1_test");
        l1.setEmail("l1_test@socsentinel.local");
        l1.setPasswordHash(passwordEncoder.encode("AnalystPass#2026"));
        l1.setFullName("L1 Test Analyst");
        l1.setActive(true);
        l1.setRoles(Set.of(l1Role));
        userRepository.save(l1);
    }

    private String loginAndExtractToken(String username, String password) throws Exception {
        String body = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.passwordHash").doesNotExist())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    @Test
    @DisplayName("Login, /me, and logout revoke token and record audit logs without leaking secrets")
    void loginMeLogoutFlow() throws Exception {
        String token = loginAndExtractToken("l1_test", "AnalystPass#2026");

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("l1_test"))
                .andExpect(jsonPath("$.data.roles[0]").value("SOC_ANALYST_L1"));

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());

        List<AuditLog> logs = auditLogRepository.findAll();
        assertThat(logs).extracting(AuditLog::getAction)
                .contains("LOGIN_SUCCESS", "LOGOUT");
        assertThat(logs).allSatisfy(log -> {
            assertThat(String.valueOf(log.getMetadataJson())).doesNotContain("AnalystPass#2026");
            assertThat(String.valueOf(log.getMetadataJson())).doesNotContain(token);
        });
    }

    @Test
    @DisplayName("Invalid credentials return 401 and record LOGIN_FAILURE audit log")
    void failedLoginIsAudited() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"l1_test\",\"password\":\"WrongPassword!\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        assertThat(auditLogRepository.findAll())
                .extracting(AuditLog::getAction)
                .contains("LOGIN_FAILURE");
    }

    @Test
    @DisplayName("SOC_ANALYST_L1 is blocked from SUPER_ADMIN user management endpoints")
    void rbacDeniesAnalystFromUserManagement() throws Exception {
        String l1Token = loginAndExtractToken("l1_test", "AnalystPass#2026");

        mockMvc.perform(get("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + l1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "unauthorized_new",
                                  "email": "unauth@socsentinel.local",
                                  "password": "StrongPassword#1",
                                  "fullName": "Should Fail",
                                  "roles": ["SOC_ANALYST_L1"]
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SUPER_ADMIN can create, update role, detect conflicts, and deactivate users")
    void adminUserManagementLifecycle() throws Exception {
        String adminToken = loginAndExtractToken("admin_test", "AdminPass#2026");

        MvcResult createResult = mockMvc.perform(post("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "l2_new",
                                  "email": "l2_new@socsentinel.local",
                                  "password": "SecurePassword#1",
                                  "fullName": "New L2 Analyst",
                                  "jobTitle": "SOC Analyst",
                                  "roles": ["SOC_ANALYST_L1"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("l2_new"))
                .andReturn();

        Long newUserId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // Duplicate username -> 409 Conflict
        mockMvc.perform(post("/api/v1/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "l2_new",
                                  "email": "other@socsentinel.local",
                                  "password": "SecurePassword#1",
                                  "fullName": "Duplicate",
                                  "roles": ["SOC_ANALYST_L1"]
                                }
                                """))
                .andExpect(status().isConflict());

        // Promote to L2 -> ROLE_CHANGED audit
        mockMvc.perform(put("/api/v1/users/" + newUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roles": ["SOC_ANALYST_L2"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles[0]").value("SOC_ANALYST_L2"));

        // Deactivate -> login rejected with 401
        mockMvc.perform(delete("/api/v1/users/" + newUserId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"l2_new\",\"password\":\"SecurePassword#1\"}"))
                .andExpect(status().isUnauthorized());

        assertThat(auditLogRepository.findAll())
                .extracting(AuditLog::getAction)
                .contains("USER_CREATED", "ROLE_CHANGED", "USER_DEACTIVATED");
    }

    @Test
    @DisplayName("Authenticated user can update profile and change password")
    void profileAndPasswordChange() throws Exception {
        String token = loginAndExtractToken("l1_test", "AnalystPass#2026");

        mockMvc.perform(put("/api/v1/auth/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Updated L1 Analyst",
                                  "email": "l1_updated@socsentinel.local",
                                  "jobTitle": "Senior L1 Analyst"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Updated L1 Analyst"));

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "AnalystPass#2026",
                                  "newPassword": "NewAnalystPass#2027"
                                }
                                """))
                .andExpect(status().isOk());

        loginAndExtractToken("l1_test", "NewAnalystPass#2027");
    }
}
