# TRACKORA — INSTALLER SECURITY ANALYSIS

**Status:** `PARTIAL` (Valid MSI CFBF packages and Windows Defender clean; all 4 installers are **unsigned** and **byte-for-byte identical**)

---

## 1. Per-File Inspection Results

| File | Size (Bytes) | Magic Header | SHA-256 | Authenticode Signature | Windows Defender (`MpCmdRun.exe -ScanType 3`) |
|---|---:|---|---|---|---|
| `TRACKORA_ for_Uploading.msi` | `106,937,316` | `D0 CF 11 E0 A1 B1 1A E1` (Valid MSI) | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `NotSigned` (No publisher cert) | `found no threats` (`EXIT=0`) |
| `TRACKORA_for_Sharing.msi` | `106,937,316` | `D0 CF 11 E0 A1 B1 1A E1` (Valid MSI) | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `NotSigned` (No publisher cert) | `found no threats` (`EXIT=0`) |
| `TRACKORA_for_Transfer.msi` | `106,937,316` | `D0 CF 11 E0 A1 B1 1A E1` (Valid MSI) | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `NotSigned` (No publisher cert) | `found no threats` (`EXIT=0`) |
| `TRACKORA_Main_Installable.msi` | `106,937,316` | `D0 CF 11 E0 A1 B1 1A E1` (Valid MSI) | `E25856F8A276C7893CD75B8E839F4CF6A80A6EB7E13981A34162BA6068183EA8` | `NotSigned` (No publisher cert) | `found no threats` (`EXIT=0`) |

## 2. Security Findings

- **Malware Scan (`PASS` locally via Windows Defender):** All 4 files scanned cleanly (`EXIT=0`).
- **Digital Signature (`FAIL` / `BLOCKED` for public trust):** All 4 MSI files are `NotSigned` (`Publisher: NONE`). Windows SmartScreen will warn end users unless signed with an EV/OV code-signing certificate.
- **Deduplication Finding:** All 4 filenames share the **exact same 106,937,316 bytes and SHA-256 hash** — they are identical copies of a single MSI binary (`TRACKORA_ for_Uploading.msi` also contains a leading space after `_`).
- **Publication State:** Not published; none were installed or executed.
