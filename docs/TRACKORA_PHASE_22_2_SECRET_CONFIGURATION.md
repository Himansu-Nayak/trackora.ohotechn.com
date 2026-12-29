# TRACKORA — PHASE 22.2 SECRET CONFIGURATION
- **Status:** `PARTIAL` (Multi-version key-rotation & fail-closed startup validation `PASS` in `SoftwareStoreServiceTest`; live `STORE_LICENSE_ENC_KEY` & `STORE_LICENSE_HMAC_KEY` unset -> `BLOCKED`).
- **Key Rotation (`LicenseKeyCryptoService`):** Supports `STORE_LICENSE_ENC_KEY_VERSION` (`v1`, `v2`, ...) and `STORE_LICENSE_PREV_KEYS` (`1:key1,2:key2`), decrypts historical `v1:...` records after rotation, and provides `reEncryptToCurrentVersion`.
- **Startup Validation (`StartupConfigurationValidator`):** Logs `STORE NOTICE` when store encryption/HMAC keys are unconfigured without printing secret values.
