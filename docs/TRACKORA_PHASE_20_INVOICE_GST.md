# TRACKORA — PHASE 20 INVOICE & GST

- **Implementation (`BillingService.calculateGst` & `Invoice`):**
  - Exact integer paise arithmetic (`subtotalPaise`, `gstPaise`, `totalPaise`), zero floating-point storage.
  - Configurable `gstRatePct` from `SubscriptionPlan` (no hardcoded tax assumptions).
  - Intra-state (`placeOfSupply` = `ODISHA`) splits into `CGST_SGST`; inter-state uses `IGST`.
  - Validates 15-character Indian GSTIN format when provided.
  - Persists immutable commercial snapshots (`planCodeSnapshot`, `planNameSnapshot`, `organisationNameSnapshot`, `billingGstin`, `billingAddress`, `placeOfSupply`) on `Invoice`.
