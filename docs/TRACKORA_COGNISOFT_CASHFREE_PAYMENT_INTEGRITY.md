# TRACKORA — COGNISOFTOHO CASHFREE PAYMENT INTEGRITY

**Status:** `PASS`

- Unknown `order_id` -> `ResourceNotFoundException` (`404`).
- Currency != `INR` or `order_amount` mismatch -> `IllegalArgumentException`.
- Server-side `fetchOrderStatus(orderId)` (`GET /pg/orders/{order_id}`) required to confirm `order_status == "PAID"` before activation when gateway is configured.
- `PAID` invoices and `VERIFIED` payments return `ALREADY_VERIFIED` on replay without extending subscriptions twice.
- Notification failures are isolated in `try/catch` so verified payments are never rolled back.
