-- Trackora Phase 21.1: Document Nature Classification & Note Original Invoice Snapshot
-- Forward-only migration; preserves all historical invoices and notes without renumbering.

ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS document_nature VARCHAR(32) NOT NULL DEFAULT 'PROVISIONAL_COMMERCIAL';

ALTER TABLE financial_notes
    ADD COLUMN IF NOT EXISTS original_invoice_number VARCHAR(48),
    ADD COLUMN IF NOT EXISTS original_invoice_issued_at TIMESTAMPTZ;
