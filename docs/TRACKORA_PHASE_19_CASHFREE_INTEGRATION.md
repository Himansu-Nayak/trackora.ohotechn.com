# TRACKORA — PHASE 19 CASHFREE INTEGRATION

**Status:** `PARTIAL` (Adapter, webhook HMAC, & server verification `PASS`; Live Sandbox `BLOCKED` pending `cfsk_ma_test_...` keys)

- `CashfreePaymentGatewayAdapter` (`2025-01-01`), `CASHFREE_LIVE_CHECKOUT_ENABLED=false`, raw-body HMAC verification, and `BillingService.processCashfreeWebhook` verified by `CashfreePaymentGatewayAdapterTest` (`5/5`) and `BillingServiceTest` (`6/6`).
