-- Trackora Phase 16: Forward-only index optimization for billing, webhook, and subscription queries.

CREATE INDEX IF NOT EXISTS idx_payment_records_gateway_order_id
    ON payment_records (gateway_order_id)
    WHERE gateway_order_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_payment_records_org_created
    ON payment_records (organisation_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_invoices_org_issued
    ON invoices (organisation_id, issued_at DESC);

CREATE INDEX IF NOT EXISTS idx_org_sub_org_status_created
    ON organisation_subscriptions (organisation_id, status, created_at DESC);
