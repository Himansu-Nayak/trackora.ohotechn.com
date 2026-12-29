# TRACKORA — PHASE 21.3 TAX PROFILE TESTS
- **Status:** `PASS` (`SupplierTaxProfileServiceTest` `5/5` test methods passed in `task-3108`).
- **Cases Verified:**
  1. `gstRegistered = false` -> `PROVISIONAL_COMMERCIAL`
  2. `taxProfileApproved = false` -> `PROVISIONAL_COMMERCIAL`
  3. Missing or invalid GSTIN -> `PROVISIONAL_COMMERCIAL` (`gstin = null`)
  4. Missing or invalid SAC -> `PROVISIONAL_COMMERCIAL` (`sacCode = null`)
  5. Missing supplier legal name, address, or state -> `PROVISIONAL_COMMERCIAL`
  6. Registration effective date in the future -> `PROVISIONAL_COMMERCIAL`; on/after effective date with explicit approval -> `TAX_INVOICE`; `reverseChargeApplicable` preserved.
- **Note:** Format checks never imply live GSTN/CBIC verification; owner/CA confirmation remains required.
