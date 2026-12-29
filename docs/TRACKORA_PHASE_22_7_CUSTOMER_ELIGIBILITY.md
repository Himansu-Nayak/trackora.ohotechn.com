# TRACKORA — PHASE 22.7 CUSTOMER & ORGANISATION ELIGIBILITY

**Status:** `PASS` (unit-verified in `SoftwareStoreServiceTest` `16/16`)

---

## 1. Verified Pre-Delivery Checks (`SoftwareStoreOrderService.dispatchLicenseEmail`)

1. `organisation.getStatus() == OrganisationStatus.ACTIVE` (rejects `PENDING_VERIFICATION`, `PENDING_APPROVAL`, `REJECTED`, `SUSPENDED`, `ARCHIVED`).
2. `buyer.getStatus() == UserStatus.ACTIVE` (invariant: only OTP-verified and approved users reach `ACTIVE`; rejects `PENDING_VERIFICATION`, `PENDING_APPROVAL`, `SUSPENDED`, `DISABLED`, `REJECTED`, `INVITED`).
3. `delivery.getOrganisationId().equals(order.getOrganisationId())`.
4. `delivery.getRecipientEmail()` matches `buyer.getEmail()`.
5. Every `SoftwareLicenseAssignment` matches both `order.getOrganisationId()` and `order.getId()`, and has `revokedAt == null`.
6. Every `SoftwareLicenseKey` exists and is in deliverable state (`ASSIGNED` or `ACTIVATED`), rejecting `REVOKED` / `EXPIRED` / `QUARANTINED` / `AVAILABLE` keys.
7. All rejection conditions verified in `SoftwareStoreServiceTest.shouldDeliverFullDecryptedKeyViaCapturingMailAdapterWithoutPersistingPlaintextInOutbox` (`PASS`).
