# TRACKORA — PHASE 21 FINANCIAL LEDGER
- **Status:** `BLOCKED` (Accounting-policy-dependent double-entry GL posting is intentionally not invented).
- **Traceability Provided:** All financial events (`SUBSCRIPTION_ORDER_CREATED`, `PAYMENT_RECORDED`, `PAYMENT_REFUNDED`, `CREDIT_NOTE_ISSUED`, `DEBIT_NOTE_ISSUED`, `SUBSCRIPTION_PLAN_UPDATED`) are immutably recorded in `audit_logs` / `subscription_audit_logs` with exact paise amounts.
- **Prerequisite:** Owner/CA-approved Chart of Accounts and revenue-recognition policy before enabling automatic double-entry journal postings.
