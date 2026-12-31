# SOC Sentinel — REST API Documentation

Base URL: `http://localhost:8080/api/v1`  
Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

All endpoints return a standard envelope:

```json
{
  "success": true,
  "message": "OK",
  "data": {},
  "timestamp": "2026-12-31T12:00:00Z"
}
```

## Authentication & Health

| Method | Path | Access | Description |
|---|---|---|---|
| `GET` | `/health` | Public | API, MySQL, and Wazuh status probe |
| `POST` | `/auth/login` | Public | Exchange username/password for JWT Bearer token |
| `POST` | `/auth/logout` | Authenticated | Revoke active JWT token (`jti` blacklist) |
| `GET` | `/auth/me` | Authenticated | Current user profile & roles |
| `PUT` | `/auth/profile` | Authenticated | Update own profile |
| `POST` | `/auth/change-password` | Authenticated | Change own password |

## Dashboard

| Method | Path | Access | Description |
|---|---|---|---|
| `GET` | `/dashboard/summary` | All SOC roles | Aggregate alert, incident, endpoint counts & Wazuh status |
| `GET` | `/dashboard/alerts-by-severity` | All SOC roles | Severity counts, incidents by status, top endpoints & categories |
| `GET` | `/dashboard/alert-trends?days=7` | All SOC roles | Daily alert trend buckets (1–90 days) |
| `GET` | `/dashboard/recent-activity` | All SOC roles | Latest alerts, incidents, endpoints, and audit logs |

## Alerts, Investigation, Incidents, Endpoints, Rules, Reports, Users, Audit, Wazuh

- **Alerts**: `GET /alerts`, `POST /alerts` (L2/L3/Admin), `GET /alerts/{id}`, `PATCH /alerts/{id}/status`, `PATCH /alerts/{id}/assign`, `PATCH /alerts/{id}/investigation`, `POST /alerts/{id}/notes`, `POST /alerts/{id}/evidence`
- **Incidents**: `GET /incidents`, `POST /incidents`, `GET /incidents/{id}`, `PATCH /incidents/{id}`, `POST /incidents/{id}/escalate`, `POST /incidents/{id}/notes`, `POST /incidents/{id}/evidence`, `POST /incidents/{id}/close` (L3/Admin only)
- **Endpoints**: `GET /endpoints`, `GET /endpoints/{id}`
- **Detection Rules**: `GET /detection-rules`, `PATCH /detection-rules/{id}` (Admin only)
- **Reports**: `GET /reports`, `GET /reports/{id}`, `GET /reports/{id}/export` (returns `application/pdf`)
- **Users**: `GET /users/analysts` (all SOC roles), `GET/POST/PUT/DELETE /users/**` (Admin only)
- **Audit Logs**: `GET /audit-logs` (Admin only)
- **Wazuh**: `GET /wazuh/status`, `GET /wazuh/alerts`, `GET /wazuh/agents`
