# Incident Response & Escalation Workflow

## Lifecycle Statuses

`OPEN` → `INVESTIGATING` → `ESCALATED` → `CONTAINED` → `RESOLVED` → `CLOSED`

## Tiered RBAC Responsibilities

- **SOC Analyst L1:** Initial triage, evidence gathering, incident creation, escalation to L2/L3. *(Blocked from closing incidents at the backend API level.)*
- **SOC Analyst L2:** Advanced log correlation, root-cause investigation, containment recommendations.
- **SOC Analyst L3:** Critical escalations, full IR coordination, **authorized incident closure** with mandatory `resolutionSummary`, and report review.
- **Super Admin:** User/role lifecycle, audit log oversight, detection rule catalog maintenance.

## Reporting & Auditability

- Every status update, reassignment, escalation, note, evidence attachment, and closure writes an immutable row to `audit_logs`.
- Closed incidents become read-only to preserve post-incident integrity.
- Export structured incident reports as PDF anytime via **Reports → PDF** (`GET /api/v1/reports/{id}/export`).
