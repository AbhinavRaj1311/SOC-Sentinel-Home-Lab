# SOC Sentinel — Security Monitoring & Incident Management Platform

Enterprise-style full-stack Security Operations Center (SOC) platform built with **React + Vite**, **Spring Boot 3 (Java 21 target)**, **MySQL 8**, **JWT + RBAC**, **OpenPDF reporting**, and pluggable **Wazuh SIEM** integration.

## Key Features

- **Strict Client-Server Separation** — Independent React SPA (`:5173`) and Spring Boot REST API (`:8080`), zero JSP/Thymeleaf, zero DB or Wazuh credentials in frontend code.
- **Authentication & RBAC** — Stateless JWT (HS256) with server-side logout revocation, BCrypt password hashing, 4 backend-enforced roles (`SUPER_ADMIN`, `SOC_ANALYST_L1`, `SOC_ANALYST_L2`, `SOC_ANALYST_L3`), profile & password management, and immutable audit logging.
- **SOC Dashboard** — Live Recharts visualizations (Alerts Over Time, Severity Breakdown, Incidents by Status, Top Endpoints & Categories) backed strictly by MySQL records — **zero hardcoded metrics or fake alerts**.
- **Security Alerts & SOC L1 Investigation Center** — Dynamic search/filtering, assignment, status tracking, raw event log viewer, **9-step investigation checklist**, classification (`TRUE_POSITIVE` / `FALSE_POSITIVE` / `INCONCLUSIVE`), notes, evidence references, and one-click escalation to Incident Management.
- **Incident Management & PDF Reporting** — Full lifecycle (`OPEN` → `INVESTIGATING` → `ESCALATED` → `CONTAINED` → `RESOLVED` → `CLOSED`), L1→L2/L3 escalation history, L3/Admin-enforced closure, structured report preview, and downloadable **OpenPDF** incident reports.
- **Pluggable Wazuh SIEM Integration** — Complete backend client (`WazuhAuthenticationService`, `WazuhApiClient`, `WazuhAgentService`, `WazuhAlertService`, `WazuhIntegrationScheduler`) and custom XML rules (`100101`–`100108`). Runtime deployment is **intentionally deferred** (`WAZUH_ENABLED=false`) for 8 GB host memory constraints; UI honestly reports `DISABLED` / `DISCONNECTED`.

## Architecture

```text
React 18 + Vite (:5173)  --[Axios / REST / JSON / JWT]-->  Spring Boot 3.3.9 (:8080)
                                                              |--> MySQL 8 (:3306) [12 tables / Flyway]
                                                              |--> Wazuh Manager (:55000) [Optional / Deferred]
```

## Tech Stack

- **Frontend:** React 18, Vite 6, Tailwind CSS 3, Axios, React Router 6, Recharts, Lucide React, React Hook Form, Zod, Vitest
- **Backend:** Java 21 target (built with JDK 22), Spring Boot 3.3.9, Spring Security 6, Spring Data JPA/Hibernate, Flyway, `jjwt 0.12.6`, SpringDoc OpenAPI 2.6, OpenPDF 2.0.3, JUnit 5, MockMvc
- **Database:** MySQL 8.0+ (12 normalized tables, Flyway migrations; H2 MySQL-mode for automated tests)

## Verified Test Results

- **Backend:** `17/17` tests passing (`AuthAndRbacIntegrationTest`, `SocCoreModulesIntegrationTest`, `ReportControllerIntegrationTest`, `WazuhIntegrationServicesTest`, `DatabaseSchemaAndRepositoriesTest`, `HealthControllerTest`, `JwtServiceTest`)
- **Frontend:** `5/5` Vitest tests passing + clean Vite production build (`2,112` modules)

## Documentation

- [Architecture](docs/architecture.md)
- [Installation Guide](docs/installation.md)
- [Database Design](docs/database-design.md)
- [API Documentation](docs/api-documentation.md)
- [Wazuh Integration (Deferred)](docs/wazuh-integration.md)
- [Detection Scenarios 1–8](docs/detection-scenarios.md)
- [SOC L1 Alert Investigation](docs/alert-investigation.md)
- [Incident Response & Escalation](docs/incident-response.md)
