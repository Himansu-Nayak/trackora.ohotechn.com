# TRACKORA — PHASE 15.7 PAYMENT ACCEPTANCE

**Status:** `BLOCKED` (Live sandbox payment scenarios require `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY`)

- Mocked/unit coverage (`BillingServiceTest` 6/6, `CashfreePaymentGatewayAdapterTest` 5/5, `PaymentWebhookControllerTest` 2/2) verifies success, failure, refund, duplicate webhook, invalid signature, replay, wrong amount, wrong currency, and single subscription activation.
- Mocked tests are explicitly not counted as live Cashfree sandbox payment evidence.
