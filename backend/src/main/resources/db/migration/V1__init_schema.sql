-- ============================================================================
-- SOC Sentinel — V1 Initial Schema (12 Normalized Tables)
-- Compatible with MySQL 8.0+ and H2 (MODE=MySQL) for automated testing.
-- ============================================================================

CREATE TABLE roles (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_roles_name UNIQUE (name)
);

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL,
    email         VARCHAR(128) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(120) NOT NULL,
    job_title     VARCHAR(100),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    last_login_at DATETIME(6),
    last_login_ip VARCHAR(64),
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);
CREATE INDEX idx_users_active ON users (active);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE endpoints (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_id           VARCHAR(64)  NOT NULL,
    hostname           VARCHAR(128) NOT NULL,
    operating_system   VARCHAR(100),
    os_version         VARCHAR(100),
    ip_address         VARCHAR(64),
    status             VARCHAR(32)  NOT NULL DEFAULT 'UNKNOWN',
    monitoring_enabled BOOLEAN      NOT NULL DEFAULT TRUE,
    last_keep_alive    DATETIME(6),
    data_source        VARCHAR(40)  NOT NULL DEFAULT 'WAZUH',
    created_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_endpoints_agent_id UNIQUE (agent_id)
);
CREATE INDEX idx_endpoints_status ON endpoints (status);
CREATE INDEX idx_endpoints_hostname ON endpoints (hostname);

CREATE TABLE detection_rules (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id            VARCHAR(64)  NOT NULL,
    title              VARCHAR(200) NOT NULL,
    description        TEXT         NOT NULL,
    severity           VARCHAR(20)  NOT NULL,
    category           VARCHAR(80)  NOT NULL,
    detection_source   VARCHAR(80)  NOT NULL,
    mitre_tactic       VARCHAR(100),
    mitre_technique    VARCHAR(64),
    enabled            BOOLEAN      NOT NULL DEFAULT TRUE,
    scenario_reference VARCHAR(120),
    created_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_detection_rules_rule_id UNIQUE (rule_id)
);
CREATE INDEX idx_detection_rules_severity ON detection_rules (severity);
CREATE INDEX idx_detection_rules_category ON detection_rules (category);
CREATE INDEX idx_detection_rules_enabled ON detection_rules (enabled);

CREATE TABLE security_alerts (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_event_id     VARCHAR(128) NOT NULL,
    rule_id             VARCHAR(64),
    detection_rule_id   BIGINT,
    title               VARCHAR(255) NOT NULL,
    description         TEXT         NOT NULL,
    severity            VARCHAR(20)  NOT NULL,
    source_ip           VARCHAR(64),
    destination_ip      VARCHAR(64),
    endpoint_id         BIGINT,
    affected_host       VARCHAR(128),
    affected_user       VARCHAR(128),
    detected_at         DATETIME(6)  NOT NULL,
    detection_source    VARCHAR(80)  NOT NULL,
    status              VARCHAR(32)  NOT NULL DEFAULT 'NEW',
    classification      VARCHAR(32),
    checklist_state     TEXT,
    raw_event_log       LONGTEXT,
    assigned_analyst_id BIGINT,
    created_at          DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at          DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_alerts_source_event_id UNIQUE (source_event_id),
    CONSTRAINT fk_alerts_detection_rule FOREIGN KEY (detection_rule_id) REFERENCES detection_rules (id) ON DELETE SET NULL,
    CONSTRAINT fk_alerts_endpoint FOREIGN KEY (endpoint_id) REFERENCES endpoints (id) ON DELETE SET NULL,
    CONSTRAINT fk_alerts_assignee FOREIGN KEY (assigned_analyst_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_alerts_severity ON security_alerts (severity);
CREATE INDEX idx_alerts_status ON security_alerts (status);
CREATE INDEX idx_alerts_detected_at ON security_alerts (detected_at);
CREATE INDEX idx_alerts_source ON security_alerts (detection_source);
CREATE INDEX idx_alerts_endpoint ON security_alerts (endpoint_id);
CREATE INDEX idx_alerts_assignee ON security_alerts (assigned_analyst_id);
CREATE INDEX idx_alerts_rule_id ON security_alerts (rule_id);

CREATE TABLE incidents (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    incident_number        VARCHAR(40)  NOT NULL,
    title                  VARCHAR(255) NOT NULL,
    description            TEXT         NOT NULL,
    severity               VARCHAR(20)  NOT NULL,
    priority               VARCHAR(20)  NOT NULL,
    status                 VARCHAR(32)  NOT NULL DEFAULT 'OPEN',
    endpoint_id            BIGINT,
    assigned_analyst_id    BIGINT,
    created_by_id          BIGINT,
    escalated_to_tier      VARCHAR(32),
    detected_at            DATETIME(6)  NOT NULL,
    investigation_findings LONGTEXT,
    containment_actions    TEXT,
    resolution_summary     TEXT,
    closed_at              DATETIME(6),
    closed_by_id           BIGINT,
    created_at             DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at             DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uk_incidents_number UNIQUE (incident_number),
    CONSTRAINT fk_incidents_endpoint FOREIGN KEY (endpoint_id) REFERENCES endpoints (id) ON DELETE SET NULL,
    CONSTRAINT fk_incidents_assignee FOREIGN KEY (assigned_analyst_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_incidents_creator FOREIGN KEY (created_by_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_incidents_closed_by FOREIGN KEY (closed_by_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_incidents_status ON incidents (status);
CREATE INDEX idx_incidents_severity ON incidents (severity);
CREATE INDEX idx_incidents_priority ON incidents (priority);
CREATE INDEX idx_incidents_assignee ON incidents (assigned_analyst_id);
CREATE INDEX idx_incidents_detected_at ON incidents (detected_at);

CREATE TABLE incident_alerts (
    incident_id BIGINT NOT NULL,
    alert_id    BIGINT NOT NULL,
    PRIMARY KEY (incident_id, alert_id),
    CONSTRAINT fk_incident_alerts_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_incident_alerts_alert FOREIGN KEY (alert_id) REFERENCES security_alerts (id) ON DELETE CASCADE
);

CREATE TABLE incident_assignments (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    incident_id    BIGINT      NOT NULL,
    assigned_by_id BIGINT,
    assigned_to_id BIGINT,
    previous_tier  VARCHAR(32),
    new_tier       VARCHAR(32),
    reason         TEXT,
    assigned_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_inc_assign_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_inc_assign_by FOREIGN KEY (assigned_by_id) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT fk_inc_assign_to FOREIGN KEY (assigned_to_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_inc_assign_incident ON incident_assignments (incident_id);

CREATE TABLE investigation_notes (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    target_type VARCHAR(20) NOT NULL,
    alert_id    BIGINT,
    incident_id BIGINT,
    author_id   BIGINT      NOT NULL,
    note_type   VARCHAR(40) NOT NULL DEFAULT 'OBSERVATION',
    content     TEXT        NOT NULL,
    created_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notes_alert FOREIGN KEY (alert_id) REFERENCES security_alerts (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_notes_author FOREIGN KEY (author_id) REFERENCES users (id) ON DELETE RESTRICT
);
CREATE INDEX idx_notes_alert ON investigation_notes (alert_id);
CREATE INDEX idx_notes_incident ON investigation_notes (incident_id);

CREATE TABLE evidence_records (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_id        BIGINT,
    incident_id     BIGINT,
    submitted_by_id BIGINT       NOT NULL,
    title           VARCHAR(200) NOT NULL,
    evidence_type   VARCHAR(60)  NOT NULL,
    reference_uri   VARCHAR(512),
    sha256_hash     VARCHAR(64),
    description     TEXT,
    collected_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_evidence_alert FOREIGN KEY (alert_id) REFERENCES security_alerts (id) ON DELETE CASCADE,
    CONSTRAINT fk_evidence_incident FOREIGN KEY (incident_id) REFERENCES incidents (id) ON DELETE CASCADE,
    CONSTRAINT fk_evidence_submitter FOREIGN KEY (submitted_by_id) REFERENCES users (id) ON DELETE RESTRICT
);
CREATE INDEX idx_evidence_alert ON evidence_records (alert_id);
CREATE INDEX idx_evidence_incident ON evidence_records (incident_id);

CREATE TABLE audit_logs (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_id        BIGINT,
    actor_username  VARCHAR(64)  NOT NULL,
    action          VARCHAR(80)  NOT NULL,
    target_resource VARCHAR(80)  NOT NULL,
    target_id       VARCHAR(64),
    result          VARCHAR(20)  NOT NULL,
    ip_address      VARCHAR(64),
    metadata_json   TEXT,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users (id) ON DELETE SET NULL
);
CREATE INDEX idx_audit_actor ON audit_logs (actor_username);
CREATE INDEX idx_audit_action ON audit_logs (action);
CREATE INDEX idx_audit_resource ON audit_logs (target_resource);
CREATE INDEX idx_audit_created_at ON audit_logs (created_at);
