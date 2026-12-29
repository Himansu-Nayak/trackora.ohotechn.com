ALTER TABLE email_outbox
    DROP CONSTRAINT IF EXISTS chk_email_outbox_status,
    ADD CONSTRAINT chk_email_outbox_status CHECK (
        status IN ('QUEUED', 'PROCESSING', 'RETRYING', 'SENT', 'FAILED', 'DEAD_LETTER')
    ),
    ADD COLUMN IF NOT EXISTS next_retry_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(120) NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_email_outbox_idempotency
    ON email_outbox (idempotency_key)
    WHERE idempotency_key IS NOT NULL;

CREATE TABLE IF NOT EXISTS onboarding_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL UNIQUE REFERENCES organisations (id) ON DELETE CASCADE,
    welcome_acknowledged BOOLEAN NOT NULL DEFAULT FALSE,
    profile_completed BOOLEAN NOT NULL DEFAULT FALSE,
    staff_invited BOOLEAN NOT NULL DEFAULT FALSE,
    plan_selected BOOLEAN NOT NULL DEFAULT FALSE,
    modules_reviewed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMPTZ NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS support_tickets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_code VARCHAR(32) NOT NULL UNIQUE,
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    created_by_user_id UUID NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    assigned_to_user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    subject VARCHAR(200) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    category VARCHAR(40) NOT NULL DEFAULT 'GENERAL',
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    first_response_at TIMESTAMPTZ NULL,
    resolved_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_ticket_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_ticket_status CHECK (
        status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_FOR_CUSTOMER', 'RESOLVED', 'CLOSED')
    )
);

CREATE INDEX IF NOT EXISTS idx_support_tickets_org_id ON support_tickets (organisation_id, created_at DESC);

CREATE TABLE IF NOT EXISTS support_ticket_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_id UUID NOT NULL REFERENCES support_tickets (id) ON DELETE CASCADE,
    author_user_id UUID NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    author_email VARCHAR(255) NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    message VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ticket_messages_ticket_id ON support_ticket_messages (ticket_id, created_at ASC);
