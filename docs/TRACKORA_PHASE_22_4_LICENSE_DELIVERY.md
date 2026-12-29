# TRACKORA — PHASE 22.4 LICENSE DELIVERY

**Status:** `PARTIAL` (Unit-verified fail-closed decryption/retry/idempotency `PASS`; live SMTP/Resend delivery `BLOCKED`)

---

## 1. Phase 22.4 Hardening & Verification

- **Fail-Closed Empty Assignment Guard & Decryption Error Persistence:** Updated `SoftwareStoreOrderService.dispatchLicenseEmail` so:
  - Orders with `0` license assignments fail closed (`delivery.markRetryOrFailed(...)`) rather than sending an empty license email.
  - `cryptoService.decrypt(k.getEncryptedKey())` runs inside the `try/catch` block so wrong-key or corrupted-ciphertext errors persist `RETRY_PENDING` / `FAILED` delivery state rather than rolling back.
- **Tests (`SoftwareStoreServiceTest`):**
  - `shouldRetryFailedDeliveryWithoutDoubleSendingAndRejectWebhookMismatches` (`PASS`)
  - `shouldPersistFailedDeliveryWhenDecryptionFailsOnWrongKey` (`PASS`)
  - `shouldHandleOutOfStockPaidOrderAndRejectCrossTenantReveal` (`PASS`)
- **External Blocker:** `RESEND_API_KEY` and `MAIL_HOST` are `UNSET`.
