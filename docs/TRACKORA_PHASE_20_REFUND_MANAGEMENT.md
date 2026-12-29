# TRACKORA — PHASE 20 REFUND MANAGEMENT

- **Status:** `PARTIAL` (Backend logic & unit tests `PASS`; live Cashfree Sandbox refund `BLOCKED` pending `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY`).
- **Implementation (`BillingService.initiateAdminRefund` & `AdminBillingController.refundPayment`):**
  - Validates `payment.getPaymentState()` is `VERIFIED` or `PARTIALLY_REFUNDED` (rejects `CREATED`/`FAILED` payments).
  - Accumulates `totalRefundedPaise = payment.getRefundedPaise() + refundPaise` and passes `totalRefundedPaise` into `payment.markRefunded(totalRefundedPaise, partial)` (fixed in Phase 20.1 so partial refunds accumulate accurately and over-refunding is prevented).
  - Calls `PaymentGatewayAdapter.initiateRefund(...)` when configured and aborts without mutating local state if the gateway refund fails.
  - Records `PAYMENT_REFUNDED` in `AuditLogService` using null-safe `payment.getId() != null ? payment.getId().toString() : payment.getGatewayOrderId()`.
- **Unit Tests (`BillingServiceTest`):** `3/3` refund tests passed (`shouldRejectRefundForUnverifiedPayment`, `shouldExecuteGatewayRefundAccumulatePartialAndRejectOverRefund`, `shouldNotMarkRefundedWhenGatewayRefundFails`).
