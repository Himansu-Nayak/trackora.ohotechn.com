# TRACKORA — COGNISOFTOHO CASHFREE ORDER CREATION

**Status:** `PASS` (Code & unit-tested; Live Cashfree order API `BLOCKED` locally until Sandbox keys are set)

- `BillingController.createOrder` (`POST /api/v1/billing/subscriptions`) authenticates `TrackoraPrincipal` and resolves `organisationId` server-side.
- `BillingService.createSubscriptionOrder` computes authoritative INR subtotal + configurable GST in integer paise, creates an `Invoice` (`ISSUED`), persists a `PaymentRecord` (`CREATED`, `idempotencyKey = "ord-" + invoiceId`), calls `CashfreePaymentGatewayAdapter.createOrder(...)`, and returns `paymentSessionId` and `environmentMode` (`sandbox` | `production`) without exposing any secret.
