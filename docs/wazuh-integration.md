# SOC Sentinel — Wazuh SIEM Integration Guide

## Current Status

Wazuh runtime execution is intentionally **deferred** (`WAZUH_ENABLED=false`) to preserve host memory on an 8 GB laptop. All backend integration classes, polling scheduler, API endpoints, and custom XML detection rules are fully implemented and unit-tested.

## Architecture

- `WazuhAuthenticationService` — Authenticates server-side via `POST /security/user/authenticate` (Basic Auth → cached JWT ~12 min TTL).
- `WazuhApiClient` — Executes authenticated GET probes with configurable timeouts and reports honest `DISABLED`, `DISCONNECTED`, or `CONNECTED` state.
- `WazuhAgentService` — Fetches `GET /agents?limit=500` and upserts hosts into the MySQL `endpoints` table.
- `WazuhAlertService` — Parses Wazuh alert JSON, maps rule level (`0–15+`) to `CRITICAL`/`HIGH`/`MEDIUM`/`LOW`/`INFO`, links `Endpoint` & `DetectionRule`, and deduplicates using unique `source_event_id`.
- `WazuhIntegrationScheduler` — Polls at `WAZUH_POLL_INTERVAL_MS` when `WAZUH_ENABLED=true`.

## Activating Later

### Option A — Lightweight Docker Manager (~500–800 MB RAM)
```powershell
docker compose --profile wazuh up -d wazuh-manager
```

### Option B — Remote / Cloud Linux VM
Install Wazuh on a separate VM and set backend environment variables:
```powershell
$env:WAZUH_ENABLED = "true"
$env:WAZUH_API_URL = "https://<WAZUH_HOST>:55000"
$env:WAZUH_API_USERNAME = "<API_USER>"
$env:WAZUH_API_PASSWORD = "<API_PASSWORD>"
$env:WAZUH_VERIFY_SSL = "true"
```

Never place Wazuh credentials inside `/frontend`.
