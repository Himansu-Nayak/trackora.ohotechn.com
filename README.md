<div align="center">

# 🛡️ TRACKORA
### *Track Smarter. Protect Better. — Enterprise Workforce Intelligence, Policy Controls & Security Platform*

[![Next.js](https://img.shields.io/badge/Next.js-16.5.3-0B1220?style=flat-square&logo=next.js)](https://nextjs.org/)
[![React](https://img.shields.io/badge/React-19.3.1-149eca?style=flat-square&logo=react)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178c6?style=flat-square&logo=typescript)](https://www.typescriptlang.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-v4.3.3-38bdf8?style=flat-square&logo=tailwindcss)](https://tailwindcss.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.1-6db33f?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21_LTS-f89820?style=flat-square&logo=openjdk)](https://adoptium.net/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17.8-4169e1?style=flat-square&logo=postgresql)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-V1--V2-cc0202?style=flat-square&logo=flyway)](backend/trackora-api/src/main/resources/db/migration/)
[![Frontend Build](https://img.shields.io/badge/Frontend_Build-36%2F36_Routes_Compiled-22c55e?style=flat-square)](frontend/)
[![Platform](https://img.shields.io/badge/Cognisoftoho_Technologies-OHOTECH-F58220?style=flat-square)](https://ohotechn.com)

[Key Features](#-key-features) · [Architecture](#-system-architecture) · [Quick Start](#-quick-start) · [Environment Variables](#-configuration--environment-variables) · [Routes & Modules](#-routes--module-registry) · [Security & Governance](#-security-privacy--governance) · [Deployment](#-production-deployment--operations)

*Official software repository for **TRACKORA** — an enterprise SaaS product by [Cognisoftoho Technologies Pvt. Ltd.](https://ohotechn.com) (`trackora.ohotechn.com`).*

</div>

---

> **Development & Release Notice:** The Next.js 16.5.3 frontend (`36/36` static routes, TypeScript, ESLint, and production build) is verified and packaged for isolated Hostinger VPS release. The Spring Boot 4.2.1 backend and PostgreSQL 17.8 database (`V1`–`V2`) are under active verification (`V2` runtime integration, authentication, and multi-tenant isolation tests are pending), so interactive portal/dashboard screens currently run on typed demo/preview data adapters.

**TRACKORA** is a multi-tenant enterprise workforce intelligence, policy governance, security alerting, and explainable analytics platform built by **Cognisoftoho Technologies Pvt. Ltd.** ([ohotechn.com](https://ohotechn.com)). Designed for transparent, authorised organisational oversight, Trackora unifies four core operational modules inside a cohesive Next.js App Router frontend and a Java 21 / Spring Boot 4.2.1 backend backed by PostgreSQL 17.8.

---

## 🌟 Key Features

### 1. Enterprise Design System & Public Platform
- **Brand & Palette Tokens:** Built on Midnight Navy (`#0B1220`), Deep Slate (`#111D30`), Trackora Orange (`#F58220`), Signal Blue (`#268FE0`), Soft Silver (`#E8EDF4`), and Surface (`#F5F6F8`), paired with module-specific accents (`#E94F54` Activity, `#268FE0` Controls, `#A34BBB` TRACKORA ALERT, `#E99B25` AI Analytics).
- **Typography Hierarchy:** Combines `Space Grotesk` for headings, `Inter` for interface and body copy, and `JetBrains Mono` for technical identifiers, telemetry timestamps, and audit codes.
- **Accessibility & Responsive Craft:** Designed for WCAG 2.2 AA compliance across desktop (`1440px+`), tablet (`768px`), and mobile (`360px`–`390px`) viewports with keyboard-accessible navigation and reduced-motion support.

### 2. Module 01 — Workforce Activity (`#E94F54`)
- **Transparent Activity Oversight:** Structured interfaces for employee activity snapshots, detailed session recordings, online/internet usage, offline file and folder usage, keyboard/typing activity, voice/conversation recordings, activity video, and ethical activity ratios.
- **Workforce Workspace:** Dedicated `/modules/activity` and `/dashboard/activity` views for attendance, work sessions, application usage, website categories, and authorised evidence review.

### 3. Module 02 — Policy Controls (`#268FE0`)
- **Proactive Restriction & Reporting:** Covers WhatsApp activity reports, email recording delivery, server recording uploads, network-level activity checks, unwanted website blocking, personal-work restrictions, keyword tracking, and objectionable keyword detection.
- **Policy Governance:** Dedicated `/modules/controls` and `/dashboard/policies` interfaces for policy creation, rule assignments, website/application restrictions, and exception workflows.

### 4. Module 03 — TRACKORA ALERT (`#A34BBB`)
- **Security & Incident Readiness:** Includes Enterprise Trackora Alert settings, antivirus and data security systems, anti-hacking protection, recording customisation, dual graphical/chart outputs, employee activity backups, and additional security layers.
- **Security Operations:** Dedicated `/modules/trackora-alert` and `/dashboard/security` workspaces for alert triage, incident tracking, device posture, security settings, and audit history.

### 5. Module 04 — AI-Based Employee Analytics (`#E99B25`)
- **Explainable Workforce Intelligence:** Covers web reputation, web presence, online integrity, unethical activity ratios, employee trustworthiness indicators, data leakage/hacking risk signals, work professionalism, and system/resource misuse insights.
- **Analytics Workspace:** Dedicated `/modules/analytics`, `/dashboard/analytics`, and `/dashboard/reports` views for trend comparisons, workload distribution, and team-level reporting.

### 6. Authenticated SaaS Workspace (`/dashboard/*`)
- **Enterprise Shell:** Multi-view workspace featuring a persistent sidebar, organisation context, breadcrumbs, search, notifications, and role-scoped navigation across Employees, Departments, Devices, Activity, Policies, Security, Analytics, Reports, Audit Logs, Settings, and Subscription management.

---

## 🏗️ System Architecture

```mermaid
graph TD
    Browser["Enterprise Admin / User Browser"] -->|HTTPS 443| Nginx["Nginx Reverse Proxy & TLS"]

    subgraph Frontend ["Next.js 16.5.3 Web Application (127.0.0.1:3100)"]
        Nginx -->|Public & App Routes| NextApp["App Router (36 Static Routes)"]
        NextApp -->|Typed Preview Adapters| DemoData["Isolated Frontend Data Adapters"]
    end

    subgraph Backend ["Spring Boot 4.2.1 API (Pending Production Readiness)"]
        Nginx -->|/api/**| SpringAPI["Spring Web MVC + GlobalExceptionHandler"]
        SpringAPI -->|Spring Data JPA / validate| Postgres[("PostgreSQL 17.8 (trackora_db)")]
        SpringAPI -->|Flyway Migrations| Flyway["V1 Extensions · V2 Identity & Orgs"]
    end
```

### Repository Layout
```text
trackora.ohotechn.com/
├── frontend/                   # Next.js 16.5.3, React 19, TypeScript, Tailwind CSS v4
│   ├── public/                 # Brand marks, logos, and static visual assets
│   └── src/app/                # App Router pages, components, modules/, dashboard/, ui/
├── backend/
│   └── trackora-api/           # Java 21, Spring Boot 4.2.1, Maven Wrapper 3.10.2, Flyway
├── database/                   # Database scripts & schema documentation
├── infrastructure/             # Deployment & Nginx/VPS configuration templates
├── docs/                       # Audits, design system, and deployment documentation
├── scripts/                    # Operational & release packaging scripts
├── .gitignore                  # Protects secrets, build outputs, and node_modules
└── README.md
```

---

## 🚀 Quick Start

### Prerequisites
- **Frontend:** Node.js 20+ and npm
- **Backend:** Java 21 LTS and PostgreSQL 17.8 (with `trackora_db` and `trackora_app` configured)

### 1. Run the Frontend (`frontend/`)
```powershell
cd frontend
npm ci
npm run dev
```
Open `http://localhost:3000` in your browser.

To run full frontend verification:
```powershell
cd frontend
npx next typegen
npx tsc --noEmit
npm run lint
npm run build
```

### 2. Build & Verify the Backend (`backend/trackora-api/`)
```powershell
cd backend/trackora-api
.\mvnw.cmd test-compile
```
> **Note:** Running full Spring Boot integration tests requires PostgreSQL 17.8 running locally with `DB_PASSWORD` configured and `pgcrypto` / `V2__identity_and_organisations.sql` privileges verified.

---

## ⚙️ Configuration & Environment Variables

### Backend Variables (`backend/trackora-api/src/main/resources/application.properties`)
| Variable | Required | Default | Description |
| :--- | :--- | :--- | :--- |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/trackora_db` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | No | `trackora_app` | Restricted application database role |
| `DB_PASSWORD` | **Yes** | None | **Secret:** PostgreSQL password for `trackora_app` |
| `SERVER_PORT` | No | `8080` | Spring Boot HTTP listening port |

### Key Backend Settings
- `spring.jpa.hibernate.ddl-auto=validate` — Strict schema validation against Flyway migrations (never auto-mutates tables).
- `spring.flyway.enabled=true` — Executes versioned SQL migrations from `db/migration` (`V1__init_extensions.sql`, `V2__identity_and_organisations.sql`).
- `CorsConfig.java` & `GlobalExceptionHandler.java` — Centralised CORS policy and structured `ApiErrorResponse` handling.

---

## 📋 Routes & Module Registry

### Public Marketing, Product & Legal Routes
- `/` — Primary Trackora homepage (Hero, 4-module showcase, enterprise platform overview, Cognisoftoho Technologies attribution)
- `/product` & `/features` — Platform capabilities and enterprise feature breakdown
- `/workforce-activity`, `/policy-controls`, `/security`, `/analytics` — Dedicated product pillar pages
- `/pricing`, `/about`, `/contact`, `/resources` — Commercial plans, company overview, enquiry desk, and documentation
- `/privacy` & `/terms` — Privacy commitments and terms of service
- `/ui` — Design system and component reference

### Authentication & Onboarding Routes
- `/login`, `/register`, `/onboarding` — Organisation sign-in, registration, and workspace onboarding flows *(preview UI adapters)*

### Dedicated Module Routes
- `/modules/activity` — Module 01: Record, Capture & Monitor Employee Activities
- `/modules/controls` — Module 02: Control, Restrict & Stop Unwanted Activities
- `/modules/trackora-alert` — Module 03: Trackora Alert Settings, Configurations & Add-ons
- `/modules/analytics` — Module 04: AI-Based Employee Analytics

### Authenticated Enterprise Workspace Routes
- `/dashboard` — Executive overview & workspace summary
- `/dashboard/employees`, `/dashboard/departments`, `/dashboard/devices` — Organisation directory & endpoint inventory
- `/dashboard/activity`, `/dashboard/policies`, `/dashboard/security`, `/dashboard/analytics` — Module operational consoles
- `/dashboard/reports`, `/dashboard/audit-logs`, `/dashboard/settings`, `/dashboard/subscription` — Reporting, compliance audit trail, tenant settings, and billing

---

## 🔒 Security, Privacy & Governance

1. **Strict Multi-Tenant Isolation Design:** Backend `Organisation` and `User` domain models (`OrganisationStatus`, `UserRole`, `UserStatus`) are structured for tenant-scoped queries and role-based access control.
2. **Least-Privilege Database Access:** Application runtime connects as `trackora_app` rather than a superuser, with Hibernate `ddl-auto=validate` enforcing Flyway migration integrity.
3. **Secret Hygiene:** `.gitignore` excludes `.env`, `.env.*`, `target/`, `.next/`, and `node_modules/`. SSH keys and database passwords are never stored in the repository.
4. **Transparent Monitoring Principles:** Trackora interfaces are built around disclosed, policy-authorised workforce governance and explainable operational indicators.

---

## 🚀 Production Deployment & Operations

Trackora is architected for isolated deployment on an existing **Hostinger KVM 4 VPS** (`Ubuntu 26.04.1 LTS`), coexisting cleanly alongside existing **OHOTECH** and **HEROINE-EV** services:

- **Target Domain:** `https://trackora.ohotechn.com`
- **Isolation Directory:** `/opt/trackora`
- **Frontend Loopback Port:** `127.0.0.1:3100` (proxied via isolated Nginx server block + Certbot TLS; never exposed directly)
- **Deployment Documentation:** Complete audit, port allocation, DNS, Nginx, operations runbook, and rollback procedures are maintained in [`docs/deployment/`](docs/deployment/MASTER_DEPLOYMENT_STATUS.md):
  - `MASTER_DEPLOYMENT_STATUS.md` — Overall release readiness and gate status
  - `VPS_DISCOVERY_REPORT.md` — Hostinger VPS hardware, port, and service inventory
  - `FRONTEND_PRODUCTION_READINESS.md` & `BACKEND_PRODUCTION_READINESS.md` — Component sign-off reports
  - `DEPLOYMENT_PORTS.md`, `DEPLOYMENT_DNS.md`, `DEPLOYMENT_NGINX.md` — Isolated networking and reverse-proxy specs
  - `OPERATIONS_RUNBOOK.md` & `ROLLBACK_REPORT.md` — Day-2 operations and rollback procedures

---

## 📜 License & Attribution

**TRACKORA** is developed and maintained by **Cognisoftoho Technologies Pvt. Ltd.** ([https://ohotechn.com](https://ohotechn.com)).  
All rights reserved. Proprietary enterprise software — see [Terms of Service](frontend/src/app/terms/page.tsx) and [Privacy Policy](frontend/src/app/privacy/page.tsx) for platform governance details.
