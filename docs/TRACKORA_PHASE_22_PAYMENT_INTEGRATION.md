# TRACKORA — PHASE 22 PAYMENT INTEGRATION
- **Implementation:** `SoftwareStoreOrderService` reuses `PaymentGatewayAdapter` (Cashfree PG API `2025-01-01`), `Invoice`, `PaymentRecord`, `FinancialDocumentNumberService`, and `SupplierTaxProfileService`.
- **Security:** Verifies raw-body Cashfree webhook signature, `INR` currency, exact order total, and server-side `fetchOrderStatus` before fulfilment. `CASHFREE_LIVE_CHECKOUT_ENABLED=false` enforced; live Sandbox `BLOCKED` pending `cfsk_ma_test_...` keys.
