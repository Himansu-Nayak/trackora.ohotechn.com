# TRACKORA — PHASE 22.3 CASHFREE SANDBOX

**Status:** `PARTIAL` (Adapter/webhook verification `PASS` in unit tests; live Cashfree Sandbox `BLOCKED`)

---

## 1. Safety & Verification

- `CASHFREE_LIVE_CHECKOUT_ENABLED` remains `false`.
- `SoftwareStoreServiceTest.shouldRetryFailedDeliveryWithoutDoubleSendingAndRejectWebhookMismatches` (`PASS`) verifies currency (`INR`) and order-amount mismatch rejection before license allocation.
- `CashfreePaymentGatewayAdapterTest` (`5/5` `PASS`) verifies signature/adapter behavior.

## 2. External Blocker

- `CASHFREE_APP_ID` and `CASHFREE_SECRET_KEY` are `UNSET` in the local environment, so live Cashfree Sandbox order creation and webhook delivery are `BLOCKED`.
