# SOC L1 Alert Investigation Guide

The **Investigation Center** (`/investigations/:alertId`) enforces a structured 9-step SOC Level 1 triage workflow persisted in MySQL:

1. **Alert received and logged** — Confirm alert metadata (`sourceEventId`, `ruleId`, `detectionSource`).
2. **Validate alert authenticity** — Verify rule logic, timestamp, and whether duplicate alerts exist.
3. **Examine relevant logs** — Inspect Windows Event IDs, Linux `auth.log`, Sysmon, or raw event payloads.
4. **Identify affected endpoint and user** — Confirm host criticality, IP address, and account privileges.
5. **Investigate suspicious activity** — Check source/destination IPs, process trees, and related events.
6. **Classify** — Mark as `TRUE_POSITIVE`, `FALSE_POSITIVE`, or `INCONCLUSIVE`.
7. **Assess severity** — Confirm or adjust priority based on business impact and lateral risk.
8. **Document evidence** — Attach log extracts, PCAP references, hashes, and analyst notes.
9. **Resolve or escalate** — Close false positives/minor resolved alerts, or click **Escalate to Incident** for deeper investigation.
