-- ============================================================================
-- SOC Sentinel — Manual Development Database Bootstrap (Optional)
-- Run in MySQL Workbench only once before starting the backend if you have
-- not yet created the database and dedicated application user.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS soc_sentinel
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Replace <STRONG_PASSWORD> before executing.
-- CREATE USER IF NOT EXISTS 'soc_app'@'localhost' IDENTIFIED BY '<STRONG_PASSWORD>';
-- GRANT ALL PRIVILEGES ON soc_sentinel.* TO 'soc_app'@'localhost';
-- FLUSH PRIVILEGES;

-- NOTE: Flyway automatically creates all 12 tables and seeds roles +
-- detection rule catalog definitions on backend startup.
-- No fake Wazuh alerts are inserted here.
