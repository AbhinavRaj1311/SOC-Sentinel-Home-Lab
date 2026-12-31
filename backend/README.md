# SOC Sentinel — Backend (Spring Boot 3)

Independent REST API server running on port `8080` under base path `/api/v1`.

## Prerequisites

- JDK 21+ (verified locally with JDK 22 targeting `--release 21`)
- MySQL 8.0+ running on `localhost:3306` with database `soc_sentinel`

## Quick Setup

1. Create the MySQL database and dedicated user:
   ```sql
   CREATE DATABASE IF NOT EXISTS soc_sentinel
     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER IF NOT EXISTS 'soc_app'@'localhost' IDENTIFIED BY '<strong_password>';
   GRANT ALL PRIVILEGES ON soc_sentinel.* TO 'soc_app'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Copy `.env.example` to `.env` (or set environment variables in PowerShell).
3. Run tests (uses in-memory H2 in MySQL compatibility mode):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
   & "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9\977a63e90f436cd6ade95b4c0e10c20c\bin\mvn.cmd" test
   ```
4. Start the server (Flyway applies `V1` and `V2` migrations automatically):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
   $env:DB_PASSWORD = "<strong_password>"
   & "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9\977a63e90f436cd6ade95b4c0e10c20c\bin\mvn.cmd" spring-boot:run
   ```
