# TRACKORA — PHASE 21 GST ENGINE
- **Implementation:** `BillingService.calculateGst` uses exact integer paise arithmetic (`subtotalPaise`, `gstPaise`, `totalPaise`), configurable `SubscriptionPlan.gstRatePct`, and splits intra-state (`ODISHA`) into `CGST_SGST` vs inter-state `IGST`.
- **Status:** `PARTIAL` — Deterministic arithmetic & snapshots `PASS`; CA confirmation required for final tax classification / SAC / exemptions.
