# TRACKORA — PHASE 20 PAYMENT VERIFICATION

- **Server-Side Verification (`BillingService`):**
  - `processCashfreeWebhook`: verifies `INR` currency and exact `order_amount` against `invoice.getTotalInr()`, and when `paymentGatewayAdapter.isConfigured()`, independently calls `fetchOrderStatus(orderId)` to confirm `PAID`, `INR`, and exact amount before activating.
  - `getOrderStatusForOrganisation`: hardened in Phase 20 to validate `"INR".equalsIgnoreCase(remote.orderCurrency())`, exact amount, persist `cfPaymentId`, and transition `EXPIRED` / `TERMINATED` orders cleanly.
  - `recordPayment`: hardened in Phase 20 so `ORG_ADMIN` / tenant users cannot pass `paymentState = "VERIFIED"` (`UnauthorizedException`); only `PLATFORM_SUPER_ADMIN` or verified Cashfree flow may mark `VERIFIED`.
