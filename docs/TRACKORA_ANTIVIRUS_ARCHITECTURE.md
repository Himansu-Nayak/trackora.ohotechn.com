# TRACKORA — Antivirus Product Architecture & Evaluation

**Date:** 2026-12-28  
**Current Implementation Status:** **BLOCKED** (No live antivirus engine or endpoint AV agent is integrated yet; currently modeled via `subscription_plans.antivirus_included = TRUE`, `devices.security_status`, and `security_incidents`).

## 1. Required Protection Scope
1. **Server-Side File / Attachment Scanning:** Scan uploaded attachments (CSV imports, support ticket attachments, employee evidence) in a quarantine staging directory before persistence—never executing uploaded files.
2. **Endpoint Antivirus Telemetry:** Windows/Linux/macOS endpoint agent status reporting (`HEALTHY`, `WARNING`, `ISOLATED`, `OFFLINE`), signature freshness, and threat quarantine events routed to `security_incidents` (Module 03 RED ALERT).

## 2. Engine Evaluation
| Option | Platform | Licensing | API / Integration | Recommendation |
|---|---|---|---|---|
| **ClamAV (`clamd` + `freshclam`)** | Linux / Docker / Windows | GPLv2 (Free commercial use as separate daemon over TCP/Unix socket) | TCP `INSTREAM` / socket scanning | **Recommended** for server-side uploaded-file scanning on the Hostinger Ubuntu VPS |
| **Commercial Endpoint SDK (Bitdefender / ESET / Defender API)** | Windows / macOS / Linux | Commercial OEM licence required | REST / Agent SDK | Required only for full workstation real-time kernel AV |

## 3. Quarantine & Safe Scanning Workflow (Target Design)
1. Upload lands in non-executable temp quarantine (`/var/lib/trackora/quarantine/`).
2. Backend streams bytes to `clamd` (`INSTREAM`) with strict size & timeout limits.
3. `OK` -> move to object storage; `FOUND` -> delete/quarantine and create a `CRITICAL` `SecurityIncident`.
4. **Blocker:** `clamd` daemon / commercial endpoint AV licence is not yet installed on local dev or VPS.
