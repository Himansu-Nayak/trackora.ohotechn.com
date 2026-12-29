# TRACKORA — PHASE 20 ORDER CREATION

- **Workflow (`BillingController.createOrder` -> `BillingService.createSubscriptionOrder`):**
  1. Authenticates customer via `TrackoraPrincipal` and resolves `organisationId` server-side.
  2. Looks up `SubscriptionPlan` from PostgreSQL and computes subtotal, GST, and total in exact integer paise (`calculateGst`) — never trusts frontend prices/totals.
  3. Generates unique `TRK-INV-...` invoice snapshot (`applyCommercialSnapshot`) with `CGST_SGST` or `IGST` breakdown and optional GSTIN validation.
  4. Uses `idempotencyKey = "ord-" + invoice.getId()` and deterministic `gatewayOrderId = "trk_" + invoiceId...` to call `CashfreePaymentGatewayAdapter.createOrder`.
  5. Persists `PaymentRecord` (`CREATED`, `amountPaise`, `gatewayName`, `gatewayOrderId`, `idempotencyKey`) and audits `SUBSCRIPTION_ORDER_CREATED`.
