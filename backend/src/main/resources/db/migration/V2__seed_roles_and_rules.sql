-- ============================================================================
-- SOC Sentinel — V2 Reference Roles & Detection Rule Catalog
-- Contains ONLY static RBAC role definitions and detection rule documentation.
-- Does NOT seed any fake alerts, fake incidents, or fake Wazuh telemetry.
-- ============================================================================

INSERT INTO roles (name, description) VALUES
    ('SUPER_ADMIN', 'Complete platform administration, user/role management, system configuration, and audit oversight'),
    ('SOC_ANALYST_L1', 'Alert monitoring, initial triage, investigation notes, incident creation, and escalation'),
    ('SOC_ANALYST_L2', 'Escalated incident investigation, advanced findings, and containment recommendations'),
    ('SOC_ANALYST_L3', 'Critical escalations, advanced incident response, authorized closure, and reporting');

INSERT INTO detection_rules (
    rule_id, title, description, severity, category, detection_source,
    mitre_tactic, mitre_technique, enabled, scenario_reference
) VALUES
    ('100101', 'Multiple Failed Windows Logon Attempts',
     'Detects 5 or more failed Windows authentication events (Event ID 4625) for the same account within 120 seconds.',
     'HIGH', 'Authentication', 'Windows Security Event Logs',
     'Credential Access', 'T1110', TRUE, 'Scenario 1'),
    ('100102', 'Repeated Failed Linux SSH Logins',
     'Detects 5 or more failed SSH login attempts from the same source IP in /var/log/auth.log within 120 seconds.',
     'HIGH', 'Authentication', 'Linux auth.log',
     'Credential Access', 'T1110.001', TRUE, 'Scenario 2'),
    ('100103', 'Suspicious PowerShell Execution',
     'Flags encoded, execution-policy-bypass, DownloadString, or IEX PowerShell command lines via Sysmon / Script Block logging.',
     'CRITICAL', 'Execution', 'Sysmon / Windows PowerShell',
     'Execution', 'T1059.001', TRUE, 'Scenario 3'),
    ('100104', 'New Local User Account Creation',
     'Alerts when a new local account is created on Windows (4720) or Linux (useradd/adduser).',
     'MEDIUM', 'Account Management', 'Windows Security / Linux auth.log',
     'Persistence', 'T1136', TRUE, 'Scenario 4'),
    ('100105', 'Unexpected Privilege Group Changes',
     'Alerts on additions to privileged groups (Administrators, Domain Admins, sudo/wheel) or sudoers changes.',
     'HIGH', 'Privilege Escalation', 'Windows Security / Linux auth.log',
     'Persistence', 'T1098', TRUE, 'Scenario 5'),
    ('100106', 'Suspicious Process Execution (LOLBin)',
     'Detects execution of commonly abused binaries (certutil, mshta, regsvr32, rundll32, bitsadmin) via Sysmon Event ID 1.',
     'HIGH', 'Execution', 'Sysmon',
     'Defense Evasion', 'T1218', TRUE, 'Scenario 6'),
    ('100107', 'Critical System Configuration Modification',
     'Alerts on file integrity changes to sshd_config, passwd, shadow, sudoers, or Windows hosts file.',
     'MEDIUM', 'Configuration Integrity', 'Wazuh FIM (syscheck)',
     'Impact', 'T1565.001', TRUE, 'Scenario 7'),
    ('100108', 'Off-Hours Authentication Activity',
     'Detects successful logons occurring outside standard operating hours (22:00 - 05:30).',
     'MEDIUM', 'Authentication', 'Windows Security / Linux auth.log',
     'Initial Access', 'T1078', TRUE, 'Scenario 8');
