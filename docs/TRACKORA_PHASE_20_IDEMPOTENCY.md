# TRACKORA — PHASE 20 IDEMPOTENCY

- **Database & Entity Constraints:**
  - `PaymentRecord.idempotencyKey` (`unique = true`) and `PaymentWebhookEvent.eventId` (`unique = true`).
  - `createSubscriptionOrder` passes `idempotencyKey = "ord-" + invoice.getId()` to Cashfree and `PaymentRecord`.
  - `processCashfreeWebhook` short-circuits if `invoice.getStatus() == "PAID"` or `payment.getPaymentState() == "VERIFIED"` (`ALREADY_VERIFIED`), and never overwrites `VERIFIED` / `REFUNDED` / `PARTIALLY_REFUNDED` with stale `FAILED`, `EXPIRED`, or `CANCELLED` events.
  - `recordPayment` rejects duplicate payments on `PAID` invoices (`DuplicateResourceException`) and returns existing record on matching `idempotencyKey`.
