# TRACKORA — PHASE 21.2 PDF VERIFICATION
- **Status:** `PASS` (`FinancialPdfServiceTest` `3/3` passed).
- **Enhancements (`FinancialPdfService`):**
  - Added word-wrapping (`addWrappedField`, `MAX_LINE_CHARS = 78`) so long customer names, addresses, and reasons wrap cleanly across lines without horizontal clipping.
  - Added automatic multi-page A4 (`595 x 842` pt) pagination (`LINES_PER_PAGE = 45`, valid `/Pages` `/Kids` `/Count` and `xref` byte offsets).
  - Clearly distinguishes `PROVISIONAL COMMERCIAL INVOICE (GSTIN/SAC PENDING)` from `TAX INVOICE`, and includes original invoice number/date on Credit/Debit Notes without fake IRNs or signatures.
