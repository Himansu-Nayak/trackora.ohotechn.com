# TRACKORA — PHASE 21.1 PDF IMPLEMENTATION
- **Status:** `PASS` (`FinancialPdfServiceTest` `2/2` passed).
- **Implementation:** Pure Java 21 A4 (`595 x 842` pt) PDF 1.4 generator (`FinancialPdfService`) with zero external dependencies, rendering directly from persisted `Invoice` and `FinancialNote` snapshots.
- **Endpoints:**
  - Tenant-scoped: `GET /api/v1/billing/invoices/{invoiceId}/pdf` and `GET /api/v1/billing/notes/{noteId}/pdf`
  - Platform Super Admin: `GET /api/v1/admin/billing/invoices/{invoiceId}/pdf` and `GET /api/v1/admin/billing/notes/{noteId}/pdf`
- **Safety:** Labels unconfirmed tax invoices as `PROVISIONAL COMMERCIAL INVOICE (GSTIN/SAC PENDING)` and never fabricates IRNs, QR codes, or digital signatures.
