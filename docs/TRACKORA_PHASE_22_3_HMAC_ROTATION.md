# TRACKORA — PHASE 22.3 HMAC FINGERPRINT ROTATION

**Status:** `PASS` (code + unit tests verified)

---

## 1. Changes Implemented

1. **`application.properties`:**
   - Added `trackora.store.license-hmac-key-version=${STORE_LICENSE_HMAC_KEY_VERSION:1}`
   - Added `trackora.store.license-previous-hmac-keys=${STORE_LICENSE_PREV_HMAC_KEYS:}`
2. **`LicenseKeyCryptoService.java`:**
   - `fingerprint(plaintextKey)` outputs versioned HMAC-SHA256 digests (`v<version>:<hex>`).
   - Added `isHmacConfigured()`, `getHmacKeyVersion()`, and `allCandidateFingerprints(plaintextKey)` returning the current versioned fingerprint, all configured previous versioned fingerprints (`STORE_LICENSE_PREV_HMAC_KEYS`), and the legacy unversioned hex digest for pre-Phase-22.3 rows.
3. **`SoftwareLicenseKeyRepository.java`:**
   - Added `boolean existsByHmacFingerprintIn(Collection<String> hmacFingerprints)`.
4. **`SoftwareLicenseImportService.java`:**
   - Updated duplicate check to `keyRepository.existsByHmacFingerprint(fp) || keyRepository.existsByHmacFingerprintIn(candidateFps)`.

## 2. Verification

- `SoftwareStoreServiceTest.shouldPreserveDuplicateDetectionAcrossHmacKeyRotation` (`PASS`):
  - Generates `v1:<hex>` under `v1` HMAC key and `v2:<hex>` under `v2` HMAC key (`v1 != v2`).
  - Confirms `allCandidateFingerprints(plain)` contains `v2`, `v1`, and unversioned hex.
  - Confirms `SoftwareLicenseImportService.importCsvRows` counts the row as duplicate (`duplicateCount=1`, `importedCount=0`) when `existsByHmacFingerprintIn(...)` matches an existing `v1` row.
