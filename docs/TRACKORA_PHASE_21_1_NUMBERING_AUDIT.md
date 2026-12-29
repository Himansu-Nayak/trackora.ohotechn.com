# TRACKORA — PHASE 21.1 NUMBERING AUDIT
- **Status:** `PASS` (Code & unit validation `PASS`; live PostgreSQL rollover `BLOCKED` pending `DB_PASSWORD`).
- **New Formats (`FinancialDocumentNumberService`):**
  - Tax / Commercial Invoice: `INV/26-27/00001` (`15` chars)
  - Credit Note: `CN/26-27/00001` (`14` chars)
  - Debit Note: `DN/26-27/00001` (`14` chars)
- **Validation:** Enforces `<= 16` characters and `^[A-Z0-9/-]{1,16}$` in `Asia/Kolkata` timezone (`resolveIndianFinancialYear`). Historical documents are preserved untouched.
