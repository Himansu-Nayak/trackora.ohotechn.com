# TRACKORA — PHASE 22.1 LICENSE DELIVERY
- **Status:** `PARTIAL` (Fail-closed decryption, masked `EmailOutbox` summary, bounded retries & `retryDelivery` `PASS` in `SoftwareStoreServiceTest`; live Resend/SMTP delivery `BLOCKED` pending `RESEND_API_KEY` / `MAIL_HOST`).
- **Fix Applied:** Removed fallback to `k.getMaskedKey()` when `cryptoService` is unconfigured — `dispatchLicenseEmail` now fails closed to `RETRY_PENDING` and never emails a masked key as a full license key.
