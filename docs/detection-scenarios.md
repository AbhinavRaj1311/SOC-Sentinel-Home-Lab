# SOC Sentinel — Security Detection Scenarios (1–8)

Controlled, non-destructive detection playbooks designed for **authorized lab systems only**. Matching custom Wazuh XML rules are located in [wazuh/detection-rules/local_rules.xml](../wazuh/detection-rules/local_rules.xml) and cataloged in `detection_rules`.

## Scenario 1 — Multiple Failed Windows Authentication Attempts (`Rule 100101` · `HIGH` · `T1110`)
- **Generation (Lab):** Perform 5+ intentional failed logins to a test Windows local account.
- **Logs:** Windows Security Event Log, Event ID `4625` (`TargetUserName`, `IpAddress`, `LogonType`).
- **Triage:** Verify source IP, check if service account or typo, correlate with `4624` (subsequent success!).
- **Evidence:** Event ID `4625`/`4624` extract, source IP, timestamp window.
- **Escalation:** Escalate to L2/Incident if followed by successful logon or distributed across accounts.

## Scenario 2 — Repeated Failed Linux SSH Logins (`Rule 100102` · `HIGH` · `T1110.001`)
- **Generation (Lab):** Run 5+ failed SSH attempts against a dedicated Ubuntu test VM.
- **Logs:** `/var/log/auth.log` (`Failed password for ... from <IP> port <PORT> ssh2`).
- **Triage:** Inspect source IP, targeted usernames (`root`, `admin`), check for `Accepted password`.
- **Evidence:** `auth.log` lines, optional Wireshark capture on port `22`.
- **Escalation:** Escalate if brute force originates externally or succeeds.

## Scenario 3 — Suspicious PowerShell Execution (`Rule 100103` · `CRITICAL` · `T1059.001`)
- **Generation (Lab):** Execute a benign base64-encoded command (`powershell -EncodedCommand ...` printing text only).
- **Logs:** Sysmon Event ID `1` (`CommandLine`, `ParentImage`) and PowerShell Event ID `4104`.
- **Triage:** Decode command line offline, verify parent process and user context.
- **Evidence:** Raw command line, decoded script text, parent PID/image hash.
- **Escalation:** Immediate escalation to L2/L3 on obfuscated download cradles or unknown parents.

## Scenario 4 — New User Account Creation (`Rule 100104` · `MEDIUM` · `T1136`)
- **Generation (Lab):** Create a temporary local test user (`net user` or `useradd`), then remove after test.
- **Logs:** Windows Event ID `4720`; Linux `/var/log/auth.log` (`useradd`).
- **Triage:** Confirm change ticket / authorized administrator action.
- **Escalation:** Escalate if unauthorized or accompanied by privilege additions.

## Scenario 5 — Unexpected Privilege Changes (`Rule 100105` · `HIGH` · `T1098`)
- **Generation (Lab):** Add/remove a test user in a privileged group (`Administrators` / `sudo`) in a lab VM.
- **Logs:** Windows Event IDs `4728`/`4732`; Linux `/var/log/auth.log` (`usermod -aG sudo`).
- **Triage:** Verify actor account, target account, and approval record.
- **Escalation:** Escalate to L2/L3 immediately if unapproved.

## Scenario 6 — Suspicious Process Execution / LOLBin (`Rule 100106` · `HIGH` · `T1218`)
- **Generation (Lab):** Run a harmless check like `certutil.exe -hashfile <localfile> SHA256` on a lab host.
- **Logs:** Sysmon Event ID `1` (`Image`, `CommandLine`, `Hashes`).
- **Triage:** Determine whether invocation was legitimate admin activity or download/proxy abuse.
- **Escalation:** Escalate if outbound connections (Sysmon Event ID `3`) or suspicious file drops occur.

## Scenario 7 — Unexpected System Configuration Changes (`Rule 100107` · `MEDIUM` · `T1565.001`)
- **Generation (Lab):** Append a benign comment to a watched test file or hosts file on a lab host.
- **Logs:** Wazuh FIM (`syscheck` rules `550`/`553`/`554`).
- **Triage:** Compare hash before/after, verify file path and change window.
- **Escalation:** Escalate if `sshd_config`, `sudoers`, or `hosts` changed outside maintenance.

## Scenario 8 — Unusual / Off-Hours Authentication (`Rule 100108` · `MEDIUM` · `T1078`)
- **Generation (Lab):** Log on to the lab host outside configured operating hours (`22:00 - 05:30`).
- **Logs:** Windows Event ID `4624`; Linux `/var/log/auth.log` (`Accepted`).
- **Triage:** Confirm shift schedule, VPN/location context, and post-login activity.
- **Escalation:** Escalate if combined with anomalous privilege or process alerts.
