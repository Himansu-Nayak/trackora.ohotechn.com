# TRACKORA — PHASE 22.5 EMAIL DELIVERY PROOF

**Status:** `PARTIAL` (Code-level capturing-provider proof `PASS`; live SMTP / Resend delivery `BLOCKED`)

---

## 1. Verified Fulfilment & Delivery Sequence

1. **Encrypted Key Lookup & Ownership Verification (`SoftwareStoreOrderService.dispatchLicenseEmail`):**
   - Verifies `delivery.getOrganisationId().equals(order.getOrganisationId())`.
   - Verifies `delivery.getRecipientEmail()` matches `buyer.getEmail()` (`userRepository.findById(order.getBuyerUserId())`).
   - Fails closed if `assignments.isEmpty()` or `!order.getOrganisationId().equals(a.getOrganisationId())`.
2. **Decryption & Masked Outbox (`EmailDeliveryService.sendMaskedOutboxEmail`):**
   - Decrypts `k.getEncryptedKey()` via `LicenseKeyCryptoService` inside `try/catch`.
   - Passes `rawBody` (containing the full decrypted key) to `JavaMailSender` / Resend HTTP transport.
   - Persists ONLY `maskedSummary` in `EmailOutbox` (`body` never contains plaintext keys) and logs only `toEmail` + `templateCode`.
3. **Test Proof (`SoftwareStoreServiceTest`):**
   - `shouldDeliverFullDecryptedKeyViaCapturingMailAdapterWithoutPersistingPlaintextInOutbox` (`PASS`):
     - Uses a real `EmailDeliveryService` with a capturing `JavaMailSender` and mocked `EmailOutboxRepository`.
     - Asserts `SimpleMailMessage.getText()` contains `TRK-FULL-PROOF-9988-7766` and does NOT contain the masked key.
     - Asserts `EmailOutbox.getBody()` does NOT contain `TRK-FULL-PROOF-9988-7766`.
     - Asserts wrong recipient (`attacker@evil.com`) is rejected (`RETRY_PENDING`), never sent, and allocates `0` new keys.
   - `shouldPersistFailedDeliveryWhenDecryptionFailsOnWrongKey` (`PASS`) & `shouldRetryFailedDeliveryWithoutDoubleSendingAndRejectWebhookMismatches` (`PASS`).

## 2. External Blocker

- `RESEND_API_KEY` and `MAIL_HOST` are `UNSET`, so live external email delivery is `BLOCKED` and not claimed from the mocked/capturing adapter test.
