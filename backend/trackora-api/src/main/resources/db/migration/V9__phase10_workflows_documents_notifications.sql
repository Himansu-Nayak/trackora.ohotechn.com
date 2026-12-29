CREATE TABLE IF NOT EXISTS workflow_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    trigger_event VARCHAR(60) NOT NULL,
    condition_json VARCHAR(1000) NULL,
    action_type VARCHAR(60) NOT NULL,
    action_config_json VARCHAR(1000) NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_by UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_wf_trigger CHECK (
        trigger_event IN (
            'LEAD_CREATED', 'LEAD_ASSIGNED', 'LEAD_STATUS_CHANGED',
            'FOLLOW_UP_OVERDUE', 'ORGANISATION_APPROVED',
            'SUBSCRIPTION_EXPIRING', 'SUPPORT_TICKET_CREATED', 'SUPPORT_SLA_APPROACHING'
        )
    ),
    CONSTRAINT chk_wf_action CHECK (
        action_type IN (
            'ASSIGN_LEAD', 'CREATE_TASK', 'SEND_NOTIFICATION',
            'SEND_EMAIL', 'ESCALATE_TO_MANAGER', 'UPDATE_FIELD', 'GENERATE_ACTIVITY'
        )
    )
);

CREATE TABLE IF NOT EXISTS workflow_executions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workflow_id UUID NOT NULL REFERENCES workflow_rules (id) ON DELETE CASCADE,
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE CASCADE,
    trigger_event VARCHAR(60) NOT NULL,
    idempotency_key VARCHAR(150) NOT NULL UNIQUE,
    status VARCHAR(24) NOT NULL,
    error_message VARCHAR(500) NULL,
    executed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_wf_exec_status CHECK (status IN ('SUCCESS', 'FAILED'))
);

CREATE TABLE IF NOT EXISTS documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE CASCADE,
    uploaded_by UUID NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    category VARCHAR(40) NOT NULL DEFAULT 'GENERAL',
    original_filename VARCHAR(255) NOT NULL,
    storage_key VARCHAR(120) NOT NULL UNIQUE,
    content_type VARCHAR(120) NOT NULL,
    size_bytes BIGINT NOT NULL,
    version_number INTEGER NOT NULL DEFAULT 1,
    scan_status VARCHAR(24) NOT NULL DEFAULT 'PENDING_SCAN',
    expires_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_doc_scan_status CHECK (scan_status IN ('PENDING_SCAN', 'CLEAN', 'QUARANTINED'))
);

CREATE INDEX IF NOT EXISTS idx_documents_org_id ON documents (organisation_id, created_at DESC);

CREATE TABLE IF NOT EXISTS in_app_notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE CASCADE,
    recipient_user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    category VARCHAR(40) NOT NULL DEFAULT 'SYSTEM',
    title VARCHAR(160) NOT NULL,
    message VARCHAR(600) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    idempotency_key VARCHAR(150) NULL UNIQUE,
    expires_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient ON in_app_notifications (recipient_user_id, is_read, created_at DESC);

CREATE TABLE IF NOT EXISTS notification_preferences (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    lead_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    billing_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    support_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
