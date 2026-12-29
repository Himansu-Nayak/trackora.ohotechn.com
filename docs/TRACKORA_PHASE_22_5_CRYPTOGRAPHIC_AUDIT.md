# TRACKORA — PHASE 22.5 CRYPTOGRAPHIC AUDIT

**Status:** `PASS` (unit-verified; production keys remain `UNSET` in local env)

---

## 1. Summary

- AES-256-GCM (`AES/GCM/NoPadding`, 12-byte random IV per encryption, 128-bit auth tag, `v<N>:` key-version prefix) verified.
- Persistent key env vars (`STORE_LICENSE_ENC_KEY`, `STORE_LICENSE_ENC_KEY_VERSION`, `STORE_LICENSE_PREV_ENC_KEYS`, `STORE_LICENSE_HMAC_KEY`, `STORE_LICENSE_HMAC_KEY_VERSION`, `STORE_LICENSE_PREV_HMAC_KEYS`); no random startup key generation.
- `reEncryptToCurrentVersion` + `allCandidateFingerprints` preserve decryption and duplicate detection across key rotations.
- Plaintext keys are never logged in `EmailDeliveryService` or `SoftwareStoreOrderService`.
