# SOC Sentinel — System Architecture

SOC Sentinel enforces strict client-server separation between the React frontend, Spring Boot REST API backend, MySQL 8 database, and optional Wazuh SIEM integration.

## High-Level Architecture

```text
+--------------------------------------+
|  React 18 + Vite Client (:5173)      |
|  Tailwind · Axios · Recharts         |
|  React Hook Form · Zod               |
|  (No DB creds, no Wazuh creds)       |
+------------------+-------------------+
                   |  HTTP / REST / JSON + JWT Bearer
                   v
+--------------------------------------+
|  Spring Boot 3.3.9 Backend (:8080)   |
|  Base Path: /api/v1                  |
|  Spring Security 6 · JWT · RBAC      |
|  JPA / Hibernate · Flyway · OpenPDF  |
|  Swagger / OpenAPI 3                 |
+---------+------------------+---------+
          |                  |
     JDBC |                  | HTTPS + Server-side JWT
          v                  v
+------------------+   +---------------------------+
| MySQL 8 (:3306)  |   | Wazuh Manager (:55000)    |
|  soc_sentinel    |   | REST API (Deferred/Opt.)  |
|  12 tables       |   | Agents: Win/Sysmon/Linux  |
+------------------+   +---------------------------+
```

## Security Boundaries

1. **Frontend isolation**: React communicates solely via Axios to `VITE_API_BASE_URL` (`http://localhost:8080/api/v1`). No direct database drivers, SQL, or Wazuh API credentials exist in `/frontend`.
2. **Backend enforcement**: Every privileged operation uses `@PreAuthorize` role checks (`SUPER_ADMIN`, `SOC_ANALYST_L1`, `SOC_ANALYST_L2`, `SOC_ANALYST_L3`) and returns standardized `ApiResponse<T>` JSON.
3. **Database integrity**: Flyway manages migrations (`V1__init_schema.sql`, `V2__seed_roles_and_rules.sql`) and Hibernate runs in `validate` mode.
4. **Honest SIEM status**: When `WAZUH_ENABLED=false` or the Wazuh Manager is unreachable, the platform accurately displays `DISABLED` or `DISCONNECTED` and never fabricates alerts.

## Backend Layering (`com.socsentinel`)

- `config/` — `SecurityConfig`, `OpenApiConfig`, `WazuhProperties`
- `controller/` — REST endpoints under `/api/v1`
- `service/` & `service/impl/` — Transactional business logic
- `repository/` — Spring Data JPA + `JpaSpecificationExecutor`
- `entity/` & `entity/enums/` — Normalized ORM models
- `dto/` & `mapper/` — API contracts & entity mappers
- `security/` — `JwtService`, `TokenBlacklistService`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `BootstrapAdminInitializer`
- `integration/` — `WazuhAuthenticationService`, `WazuhApiClient`, `WazuhAgentService`, `WazuhAlertService`
- `scheduler/` — `WazuhIntegrationScheduler`
- `exception/` — `GlobalExceptionHandler` & domain exceptions
