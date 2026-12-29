-- Trackora Phase 23: Performance indexes backed by EXPLAIN ANALYZE and repository workload
CREATE INDEX IF NOT EXISTS idx_sw_deliveries_status_created
    ON software_license_deliveries (status, created_at);

CREATE INDEX IF NOT EXISTS idx_organisations_status
    ON organisations (status);

CREATE INDEX IF NOT EXISTS idx_invoices_status
    ON invoices (status);

CREATE INDEX IF NOT EXISTS idx_sw_products_sales_created
    ON software_products (sales_status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_sw_audit_created
    ON software_audit_events (created_at DESC);
