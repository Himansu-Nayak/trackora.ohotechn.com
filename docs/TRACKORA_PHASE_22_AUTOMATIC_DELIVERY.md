# TRACKORA — PHASE 22 AUTOMATIC DELIVERY
- **Implementation:** `SoftwareStoreOrderService.fulfillPaidOrder` + `SoftwareLicenseDelivery` + `EmailDeliveryService.sendMaskedOutboxEmail`.
- **Out-of-Stock Policy:** If `lockNextAvailableKey` returns empty after payment, order stays `PAID` with status `OUT_OF_STOCK`, no key is invented, and `PLATFORM_SUPER_ADMIN` is alerted.
- **Email Outbox Safety:** `EmailOutbox` stores only a masked summary (`keys masked`), never plaintext keys. Live email delivery remains `BLOCKED` (`RESEND_API_KEY` / `MAIL_HOST` unset).
