CREATE TABLE IF NOT EXISTS campaigns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    source VARCHAR(60) NOT NULL,
    budget_inr NUMERIC(12,2) NOT NULL DEFAULT 0.00,
    starts_at TIMESTAMPTZ NULL,
    ends_at TIMESTAMPTZ NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_by UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_campaign_status CHECK (status IN ('PLANNED', 'ACTIVE', 'PAUSED', 'COMPLETED'))
);

ALTER TABLE leads
    ADD COLUMN IF NOT EXISTS lead_score INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS campaign_id UUID NULL REFERENCES campaigns (id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS merged_into_lead_id UUID NULL REFERENCES leads (id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_leads_campaign_id ON leads (campaign_id);

CREATE TABLE IF NOT EXISTS staff_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    assigned_to_user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    lead_id UUID NULL REFERENCES leads (id) ON DELETE SET NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000) NULL,
    due_at TIMESTAMPTZ NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    completed_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_staff_task_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED', 'OVERDUE')),
    CONSTRAINT chk_staff_task_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL'))
);

CREATE INDEX IF NOT EXISTS idx_staff_tasks_assignee ON staff_tasks (assigned_to_user_id, status);

ALTER TABLE support_tickets
    ADD COLUMN IF NOT EXISTS satisfaction_rating INTEGER NULL,
    ADD COLUMN IF NOT EXISTS satisfaction_feedback VARCHAR(500) NULL,
    DROP CONSTRAINT IF EXISTS chk_ticket_satisfaction_rating,
    ADD CONSTRAINT chk_ticket_satisfaction_rating CHECK (
        satisfaction_rating IS NULL OR (satisfaction_rating >= 1 AND satisfaction_rating <= 5)
    );
