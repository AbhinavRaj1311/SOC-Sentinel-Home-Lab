# SOC Sentinel — Database Design (MySQL 8)

Managed via Flyway migrations (`V1__init_schema.sql`, `V2__seed_roles_and_rules.sql`). A matching reference DDL is kept at [database/schema.sql](../database/schema.sql).

## Normalized Tables (12)

| Table | Purpose | Key Constraints & Indexes |
|---|---|---|
| `roles` | Static RBAC roles (`SUPER_ADMIN`, `SOC_ANALYST_L1/L2/L3`) | `UNIQUE(name)` |
| `users` | Analyst accounts, BCrypt hashes, active flag, last login metadata | `UNIQUE(username)`, `UNIQUE(email)`, `INDEX(active)` |
| `user_roles` | Many-to-many user ↔ role mapping | Composite PK `(user_id, role_id)` |
| `endpoints` | Wazuh agent inventory & monitoring status | `UNIQUE(agent_id)`, `INDEX(status)`, `INDEX(hostname)` |
| `detection_rules` | App-level detection rule catalog (Scenarios 1–8) | `UNIQUE(rule_id)`, `INDEX(severity)`, `INDEX(category)` |
| `security_alerts` | Normalized security alerts with deduplication & 9-step checklist | `UNIQUE(source_event_id)`, indexes on `severity`, `status`, `detected_at`, `endpoint_id`, `assigned_analyst_id`, `rule_id` |
| `incidents` | Incident cases, findings, containment, resolution | `UNIQUE(incident_number)`, indexes on `status`, `severity`, `priority`, `detected_at` |
| `incident_alerts` | Many-to-many incident ↔ alert correlation | Composite PK `(incident_id, alert_id)` |
| `incident_assignments` | Tier assignment & escalation history | `INDEX(incident_id)` |
| `investigation_notes` | Timestamped analyst notes on alerts or incidents | `INDEX(alert_id)`, `INDEX(incident_id)` |
| `evidence_records` | Evidence URIs, types, SHA-256 hashes | `INDEX(alert_id)`, `INDEX(incident_id)` |
| `audit_logs` | Immutable security & platform audit trail | Indexes on `actor_username`, `action`, `target_resource`, `created_at` |

## Data Integrity Rules

- Enumerated values are stored as `VARCHAR` (`@Enumerated(EnumType.STRING)`) for safe schema evolution and cross-dialect test compatibility.
- Timestamps use UTC `DATETIME(6)`.
- Plaintext passwords and JWT secrets are **never** stored anywhere in the database.
