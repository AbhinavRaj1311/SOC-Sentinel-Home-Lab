# SOC Sentinel — Installation & Setup Guide

## Prerequisites

- **JDK 21+** (verified locally with JDK 22 targeting `--release 21`)
- **MySQL 8.0+** running on `localhost:3306`
- **Node.js 20+** and npm (verified with Node `v22.23.2` / npm `10.9.8`)
- **Maven 3.9+** (cached locally under `~\.m2\wrapper\dists\apache-maven-3.9.9`)

## 1. Prepare MySQL Database

Run once in **MySQL Workbench**:

```sql
CREATE DATABASE IF NOT EXISTS soc_sentinel
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'soc_app'@'localhost' IDENTIFIED BY '<YOUR_STRONG_PASSWORD>';
GRANT ALL PRIVILEGES ON soc_sentinel.* TO 'soc_app'@'localhost';
FLUSH PRIVILEGES;
```

Flyway automatically creates all 12 tables and seeds the 4 RBAC roles + 8 detection rules on backend startup.

## 2. Run Backend (`:8080`)

```powershell
Set-Location "e:\Brillio\SOC-Sentinel\backend"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
$env:DB_PASSWORD = "<YOUR_STRONG_PASSWORD>"
$env:JWT_SECRET = "<RANDOM_64_CHAR_SECRET>"
$env:BOOTSTRAP_ADMIN_ENABLED = "true"
$env:BOOTSTRAP_ADMIN_PASSWORD = "<ADMIN_PASSWORD>"

& "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9\977a63e90f436cd6ade95b4c0e10c20c\bin\mvn.cmd" spring-boot:run
```

> After the initial `SUPER_ADMIN` account is created, set `BOOTSTRAP_ADMIN_ENABLED=false` on subsequent runs.

- Health check: `http://localhost:8080/api/v1/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## 3. Run Frontend (`:5173`)

```powershell
Set-Location "e:\Brillio\SOC-Sentinel\frontend"
Copy-Item .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173` and sign in with your bootstrapped administrator account.

## 4. Running Automated Tests

- **Backend (uses H2 in MySQL compatibility mode — no live MySQL needed):**
  ```powershell
  $env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
  Set-Location "e:\Brillio\SOC-Sentinel\backend"
  & "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.9\977a63e90f436cd6ade95b4c0e10c20c\bin\mvn.cmd" test -B
  ```
- **Frontend (Vitest + production build):**
  ```powershell
  Set-Location "e:\Brillio\SOC-Sentinel\frontend"
  npm test
  npm run build
  ```
