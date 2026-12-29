# TRACKORA — PHASE 21 REFUND ADJUSTMENTS
- **Status:** `PARTIAL` — `BillingService.initiateAdminRefund` accumulates `totalRefundedPaise`, prevents over-refunding, and aborts on gateway failure (`3/3` unit tests pass); live Cashfree Sandbox refund `BLOCKED`.
- **Distinctness:** Cash refunds (`PaymentRecord`) and commercial/tax adjustments (`FinancialNote`) are kept distinct and linked via optional `paymentId`.
