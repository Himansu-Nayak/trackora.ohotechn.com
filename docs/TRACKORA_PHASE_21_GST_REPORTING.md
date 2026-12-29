# TRACKORA — PHASE 21 GST REPORTING
- **Implementation:** `FinancialOperationsService.exportGstRegisterCsv(financialYear)` and `GET /api/v1/admin/billing/gst-register.csv`.
- **Contents:** Exports persisted `INVOICE`, `CREDIT_NOTE`, and `DEBIT_NOTE` snapshots (`DocType,DocNumber,FinancialYear,IssuedAt,OrganisationName,CustomerGSTIN,PlaceOfSupply,TaxType,TaxableINR,CGST_INR,SGST_INR,IGST_INR,TotalINR,Status`).
- **Disclaimer:** Exported register is a financial reconciliation aid, not a filed GST return.
