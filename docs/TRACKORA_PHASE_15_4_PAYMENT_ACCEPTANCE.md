# TRACKORA — PHASE 15.4 PAYMENT ACCEPTANCE

**Status:** `BLOCKED` (Live Cashfree Sandbox checkout & webhook delivery require `CASHFREE_APP_ID` / `CASHFREE_SECRET_KEY` sandbox credentials)

- Mocked/unit acceptance (`BillingServiceTest` 6/6, `CashfreePaymentGatewayAdapterTest` 5/5) verifies order creation, server-side `GET /pg/orders/{id}` verification, INR + exact amount checks, invoice generation, single subscription activation, and customer/admin notification isolation.
- Live Cashfree Sandbox payment acceptance remains `BLOCKED` and is not claimed as operational.
