# Wazuh SIEM Integration (Deferred Setup)

Local execution of Wazuh is currently deferred to avoid high RAM usage on an 8 GB host.
All integration hooks in the Spring Boot backend (`integration/`, `scheduler/`, and `application.yml`)
and rule/configuration files here are ready to enable later without code refactoring.

## Options to Enable Later

1. **Lightweight Docker Manager only** (~500–800 MB RAM):
   ```powershell
   docker compose --profile wazuh up -d wazuh-manager
   ```
2. **Remote / Cloud VM**: Run the full Wazuh stack (Manager + Indexer + Dashboard) on a Linux VM and set:
   ```text
   WAZUH_ENABLED=true
   WAZUH_API_URL=https://<your-wazuh-host>:55000
   WAZUH_API_USERNAME=<api-user>
   WAZUH_API_PASSWORD=<api-password>
   ```

When `WAZUH_ENABLED=false` (default) or the server is unreachable, SOC Sentinel accurately reports
`DISABLED` or `DISCONNECTED` and never generates fake alerts labeled as Wazuh events.
