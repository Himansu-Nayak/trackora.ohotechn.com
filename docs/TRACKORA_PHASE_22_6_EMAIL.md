# TRACKORA — PHASE 22.6 EMAIL VERIFICATION

**Status:** `PARTIAL` (Code-level verification, TLS hardening & capturing-provider proof `PASS`; live SMTP/Resend send `BLOCKED`)

---

## 1. Phase 22.6 Enhancements

- **SMTP TLS Hardening (`application.properties`):**
  - Added `spring.mail.properties.mail.smtp.starttls.required=true` and `spring.mail.properties.mail.smtp.ssl.checkserveridentity=true` alongside `starttls.enable=true` and `auth=true`, preventing insecure plaintext SMTP downgrade in production.
- **Buyer Active/Verified & Order-Scoped Assignment Checks (`SoftwareStoreOrderService.dispatchLicenseEmail`):**
  - Enforces `buyer.getStatus() == UserStatus.ACTIVE` (rejecting unverified `PENDING_VERIFICATION` and inactive/suspended buyers).
  - Enforces `delivery.getRecipientEmail()` matches `buyer.getEmail()` and `delivery.getOrganisationId()` matches `order.getOrganisationId()`.
  - Enforces each assignment's `organisationId` and `orderId` match `order`.
  - Decrypts full key only inside the worker `try/catch` block, passes full key to `EmailDeliveryService.sendMaskedOutboxEmail`, stores only masked summary in `EmailOutbox`, and logs zero plaintext keys.
- **Tests (`SoftwareStoreServiceTest`):**
  - `shouldDeliverFullDecryptedKeyViaCapturingMailAdapterWithoutPersistingPlaintextInOutbox` (`PASS`) verifies valid delivery, wrong-recipient rejection, and `PENDING_VERIFICATION` buyer rejection.
- **External Blocker:** `RESEND_API_KEY` and `MAIL_HOST` are `UNSET`, so live provider delivery is `BLOCKED`.
