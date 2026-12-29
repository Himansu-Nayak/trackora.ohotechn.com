# TRACKORA — PHASE 22 SECURITY
- **License Key Protection:** AES-256-GCM authenticated encryption + separate keyed HMAC-SHA256 duplicate fingerprint (`LicenseKeyCryptoService`), masked-by-default UI/API, and audited `revealLicenseKey` with strict tenant ownership check.
- **Import & Storage Security:** Rejects formula prefixes (`=`, `+`, `@`), validates `.msi`/`.exe` binary headers, prevents path traversal, and enforces 15-minute single-use `SoftwareDownloadToken`.
- **Payment & Webhook Integrity:** Routes `sto_*` webhooks through `PaymentWebhookController` raw-body HMAC + replay protection + server-side `fetchOrderStatus` verification.
- **Secret Scan:** `.\scripts\scan_secrets.ps1` passed (`0` secrets detected).
