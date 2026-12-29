ALTER TABLE support_tickets
    ADD COLUMN IF NOT EXISTS response_sla_due_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS resolution_sla_due_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS reopened_count INTEGER NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS payment_webhook_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gateway_name VARCHAR(40) NOT NULL,
    event_id VARCHAR(120) NOT NULL UNIQUE,
    invoice_number VARCHAR(40) NULL,
    event_status VARCHAR(32) NOT NULL,
    signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
