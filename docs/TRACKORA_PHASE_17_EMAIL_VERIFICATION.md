# TRACKORA — PHASE 17 EMAIL VERIFICATION

**Status:** `PASS` (OTP logic & PostgreSQL atomic consumption `PASS`; Live SMTP/Resend `BLOCKED` pending `RESEND_API_KEY`)

- `OtpService`: generates `SecureRandom` 6-digit OTP, stores BCrypt hash in `email_otp_tokens` (`15m` expiry, `5` max attempts, `60s` resend cooldown).
- `EmailOtpTokenRepository.consumeIfUnconsumed`: atomic `UPDATE ... WHERE id = :id AND consumedAt IS NULL` prevents concurrent reuse.
- Verified by `OtpServiceTest` (`2/2`) and `TrackoraPostgresIntegrationTest.shouldPersistAndConsumeOtpAtomicallyOnceInPostgres`.
