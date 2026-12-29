# TRACKORA — PHASE 21.2 TAX ELIGIBILITY
- **Status:** `PARTIAL` (Explicit approval engine & validation `PASS`; owner/CA approval of live supplier GSTIN/SAC remains `BLOCKED`).
- **Implementation (`SupplierTaxProfileService`):**
  - Requires explicit `trackora.billing.gst-registered=true` AND `trackora.billing.tax-profile-approved=true`, valid 15-char GSTIN, 4–8 digit SAC, non-blank legal name/address/state, and `issueDateIst >= registrationEffectiveFrom`.
  - Never infers `TAX_INVOICE` solely from non-empty GSTIN/SAC fields; defaults to `PROVISIONAL_COMMERCIAL`.
- **Tests:** `SupplierTaxProfileServiceTest` (`1/1` passed).
