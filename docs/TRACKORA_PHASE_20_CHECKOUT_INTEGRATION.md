# TRACKORA — PHASE 20 CHECKOUT INTEGRATION

- **Frontend (`frontend/src/app/dashboard/billing/page.tsx`):**
  - Loads `https://sdk.cashfree.com/js/v3/cashfree.js` dynamically on demand.
  - Invokes `window.Cashfree({ mode: res.gatewayOrder.environmentMode ?? "sandbox" }).checkout({ paymentSessionId, redirectTarget: "_self" })` only when `gatewayOrder.configured && gatewayOrder.paymentSessionId`.
  - Never receives `CASHFREE_SECRET_KEY` and never activates a subscription from browser callbacks.
  - On return (`?order_id=...`) or manual **"Refresh Status"** click on pending orders, queries `GET /api/v1/billing/orders/{orderId}/status` (`getBillingOrderStatus`) for authoritative backend verification.
- **Live Sandbox Checkout Status:** `BLOCKED` until `CASHFREE_APP_ID` and `CASHFREE_SECRET_KEY` (`cfsk_ma_test_...`) are configured.
