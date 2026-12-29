# TRACKORA — PHASE 22.4 DATABASE SCHEMA COMPATIBILITY

**Status:** `PASS` (schema & entity definition compatibility verified; live PostgreSQL execution `BLOCKED` — see `TRACKORA_PHASE_22_4_POSTGRESQL.md`)

---

## 1. `software_license_keys.hmac_fingerprint` Inspection

- **Flyway `V14__phase22_software_store.sql`:**
  - `hmac_fingerprint VARCHAR(128) NOT NULL UNIQUE`
  - `idx_sw_license_alloc ON software_license_keys (product_id, status, created_at)`
- **JPA Entity `SoftwareLicenseKey.java`:**
  - `@Column(name = "hmac_fingerprint", nullable = false, unique = true, length = 128)`
- **Compatibility Assessment:**
  - Versioned format `v<N>:<64-character SHA-256 hex>` requires `67` characters (`v1:...`) or `68` characters (`v10:...`), well within `VARCHAR(128)`.
  - No schema widening migration is required; historical unversioned `64`-char hex rows and versioned `v<N>:<64-hex>` rows coexist safely under the same `UNIQUE` constraint.
  - `SoftwareLicenseKeyRepository.existsByHmacFingerprintIn(Collection<String>)` + `LicenseKeyCryptoService.allCandidateFingerprints(plaintext)` preserve duplicate detection across legacy unversioned, `v1`, and rotated `v2+` HMAC keys (`SoftwareStoreServiceTest.shouldPreserveDuplicateDetectionAcrossHmacKeyRotation` `PASS`).
