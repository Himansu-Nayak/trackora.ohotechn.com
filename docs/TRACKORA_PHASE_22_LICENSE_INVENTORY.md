# TRACKORA — PHASE 22 LICENSE INVENTORY
- **Implementation:** `LicenseKeyCryptoService` (AES-256-GCM + separate keyed HMAC-SHA256 fingerprint + `****-****-XXXX` masking) and `SoftwareLicenseKey`.
- **Fail-Closed Policy:** Throws `IllegalStateException` if `STORE_LICENSE_ENC_KEY` / `STORE_LICENSE_HMAC_KEY` are unset; never stores plaintext keys or logs keys in exceptions/audit logs.
- **Authorized Reveal:** `POST /api/v1/store/licenses/{assignmentId}/reveal` verifies tenant ownership (or `PLATFORM_SUPER_ADMIN`) and writes `LICENSE_KEY_REVEALED` to `software_audit_events`.
