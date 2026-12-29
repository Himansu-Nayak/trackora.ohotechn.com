-- Trackora Phase 21: Financial Operations, Supplier Snapshot, Sequential Numbering, and Credit/Debit Notes
-- Forward-only migration; preserves all historical invoices and payment records.

ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS supplier_legal_name VARCHAR(200),
    ADD COLUMN IF NOT EXISTS supplier_gstin VARCHAR(32),
    ADD COLUMN IF NOT EXISTS supplier_address TEXT,
    ADD COLUMN IF NOT EXISTS supplier_state VARCHAR(80),
    ADD COLUMN IF NOT EXISTS financial_year VARCHAR(16),
    ADD COLUMN IF NOT EXISTS sac_code VARCHAR(16);

CREATE TABLE IF NOT EXISTS document_sequences (
    doc_type       VARCHAR(24) NOT NULL,
    financial_year VARCHAR(16) NOT NULL,
    last_seq       BIGINT NOT NULL DEFAULT 0,
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (doc_type, financial_year)
);

CREATE TABLE IF NOT EXISTS financial_notes (
    id                  UUID PRIMARY KEY,
    note_number         VARCHAR(48) NOT NULL UNIQUE,
    note_type           VARCHAR(16) NOT NULL CHECK (note_type IN ('CREDIT_NOTE', 'DEBIT_NOTE')),
    financial_year      VARCHAR(16) NOT NULL,
    invoice_id          UUID NOT NULL REFERENCES invoices(id) ON DELETE RESTRICT,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    payment_id          UUID,
    taxable_paise       BIGINT NOT NULL CHECK (taxable_paise > 0),
    gst_rate_pct        NUMERIC(5, 2) NOT NULL,
    cgst_paise          BIGINT NOT NULL DEFAULT 0,
    sgst_paise          BIGINT NOT NULL DEFAULT 0,
    igst_paise          BIGINT NOT NULL DEFAULT 0,
    total_paise         BIGINT NOT NULL CHECK (total_paise > 0),
    tax_type            VARCHAR(16) NOT NULL,
    currency            VARCHAR(10) NOT NULL DEFAULT 'INR',
    reason              TEXT NOT NULL,
    supplier_legal_name VARCHAR(200),
    supplier_gstin      VARCHAR(32),
    supplier_address    TEXT,
    billing_org_name    VARCHAR(200),
    billing_gstin       VARCHAR(32),
    issued_by           UUID,
    issued_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_financial_notes_org_issued
    ON financial_notes (organisation_id, issued_at DESC);

CREATE INDEX IF NOT EXISTS idx_financial_notes_invoice
    ON financial_notes (invoice_id);
