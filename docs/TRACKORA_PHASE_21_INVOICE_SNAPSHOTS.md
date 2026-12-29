# TRACKORA — PHASE 21 INVOICE SNAPSHOTS
- **Implementation:** `Invoice.applyCommercialSnapshot(...)` and `Invoice.applySupplierSnapshot(...)` persist plan, recipient, GSTIN, place of supply, tax breakdown, supplier legal name, supplier GSTIN, supplier address, supplier state, financial year, and SAC on the issued `Invoice` row.
- **Immutability:** Subsequent changes to `SubscriptionPlan` or `trackora.billing.*` configuration do not mutate historical `Invoice` rows.
