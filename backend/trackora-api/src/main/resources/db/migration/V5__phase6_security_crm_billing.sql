ALTER TABLE organisations
    ADD COLUMN IF NOT EXISTS rejection_reason VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS reviewed_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS reviewed_by UUID NULL,
    ADD COLUMN IF NOT EXISTS industry VARCHAR(100) NULL,
    ADD COLUMN IF NOT EXISTS phone VARCHAR(40) NULL,
    ADD COLUMN IF NOT EXISTS address VARCHAR(300) NULL;

ALTER TABLE users
    DROP CONSTRAINT IF EXISTS chk_users_role,
    ADD CONSTRAINT chk_users_role CHECK (
        role IN (
            'PLATFORM_SUPER_ADMIN',
            'SALES_MANAGER',
            'SALES_EXECUTIVE',
            'SUPPORT',
            'ORG_ADMIN',
            'HR_ADMIN',
            'SECURITY_ADMIN',
            'DEPARTMENT_MANAGER',
            'EMPLOYEE'
        )
    ),
    DROP CONSTRAINT IF EXISTS chk_users_tenant_ownership,
    ADD CONSTRAINT chk_users_tenant_ownership CHECK (
        (role IN ('PLATFORM_SUPER_ADMIN', 'SALES_MANAGER', 'SALES_EXECUTIVE', 'SUPPORT') AND organisation_id IS NULL)
        OR (role NOT IN ('PLATFORM_SUPER_ADMIN', 'SALES_MANAGER', 'SALES_EXECUTIVE', 'SUPPORT') AND organisation_id IS NOT NULL)
    );

CREATE TABLE user_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE CASCADE,
    ip_address VARCHAR(64) NULL,
    user_agent VARCHAR(300) NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_sessions_user_id ON user_sessions (user_id, created_at DESC);

CREATE TABLE login_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    email VARCHAR(255) NOT NULL,
    success BOOLEAN NOT NULL,
    ip_address VARCHAR(64) NULL,
    user_agent VARCHAR(300) NULL,
    suspicious BOOLEAN NOT NULL DEFAULT FALSE,
    failure_reason VARCHAR(255) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_login_history_email ON login_history (LOWER(email), created_at DESC);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE SET NULL,
    actor_user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    actor_email VARCHAR(255) NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(80) NULL,
    details VARCHAR(1000) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at DESC);
CREATE INDEX idx_audit_logs_org_id ON audit_logs (organisation_id, created_at DESC);

CREATE TABLE email_outbox (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_email VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    template_code VARCHAR(60) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'QUEUED',
    retry_count INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(500) NULL,
    sent_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_email_outbox_status CHECK (status IN ('QUEUED', 'SENT', 'FAILED'))
);

CREATE INDEX idx_email_outbox_status ON email_outbox (status, created_at DESC);

ALTER TABLE leads
    DROP CONSTRAINT IF EXISTS chk_leads_status,
    ADD CONSTRAINT chk_leads_status CHECK (
        status IN (
            'NEW', 'OTP_SENT', 'EMAIL_VERIFIED', 'PENDING_APPROVAL',
            'APPROVED', 'ASSIGNED', 'CONTACTED', 'FOLLOW_UP',
            'QUALIFIED', 'CONVERTED', 'LOST', 'REJECTED'
        )
    ),
    ADD COLUMN IF NOT EXISTS lead_code VARCHAR(32) NULL,
    ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    ADD COLUMN IF NOT EXISTS assigned_to_user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    ADD COLUMN IF NOT EXISTS next_follow_up_at TIMESTAMPTZ NULL,
    ADD COLUMN IF NOT EXISTS lost_reason VARCHAR(500) NULL,
    ADD COLUMN IF NOT EXISTS converted_at TIMESTAMPTZ NULL;

CREATE INDEX IF NOT EXISTS idx_leads_assigned_to ON leads (assigned_to_user_id);
CREATE INDEX IF NOT EXISTS idx_leads_status ON leads (status);
CREATE INDEX IF NOT EXISTS idx_leads_follow_up ON leads (next_follow_up_at);

CREATE TABLE lead_activities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    lead_id UUID NOT NULL REFERENCES leads (id) ON DELETE CASCADE,
    actor_user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    actor_email VARCHAR(255) NULL,
    activity_type VARCHAR(40) NOT NULL,
    comment VARCHAR(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_lead_activities_lead_id ON lead_activities (lead_id, created_at DESC);

CREATE TABLE subscription_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    base_price_inr NUMERIC(12,2) NOT NULL,
    gst_rate_pct NUMERIC(5,2) NOT NULL DEFAULT 18.00,
    paid_years INTEGER NOT NULL,
    bonus_years INTEGER NOT NULL DEFAULT 0,
    total_validity_years INTEGER NOT NULL,
    antivirus_included BOOLEAN NOT NULL DEFAULT TRUE,
    max_users INTEGER NOT NULL DEFAULT 50,
    max_devices INTEGER NOT NULL DEFAULT 50,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO subscription_plans (code, name, base_price_inr, gst_rate_pct, paid_years, bonus_years, total_validity_years, antivirus_included, max_users, max_devices)
VALUES
    ('PLAN_1Y', 'Annual Protection (1 Year)', 2000.00, 18.00, 1, 0, 1, TRUE, 50, 50),
    ('PLAN_5Y_1Y_FREE', '5 Years + 1 Year Free (6 Years Total)', 10000.00, 18.00, 5, 1, 6, TRUE, 250, 250)
ON CONFLICT (code) DO NOTHING;

CREATE TABLE organisation_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    plan_id UUID NOT NULL REFERENCES subscription_plans (id) ON DELETE RESTRICT,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING_PAYMENT',
    starts_at TIMESTAMPTZ NULL,
    expires_at TIMESTAMPTZ NULL,
    auto_renew BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_org_sub_status CHECK (status IN ('PENDING_PAYMENT', 'ACTIVE', 'EXPIRED', 'CANCELLED'))
);

CREATE INDEX idx_org_subs_org_id ON organisation_subscriptions (organisation_id, created_at DESC);

CREATE TABLE invoices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_number VARCHAR(40) NOT NULL UNIQUE,
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    subscription_id UUID NOT NULL REFERENCES organisation_subscriptions (id) ON DELETE RESTRICT,
    subtotal_inr NUMERIC(12,2) NOT NULL,
    gst_rate_pct NUMERIC(5,2) NOT NULL,
    gst_amount_inr NUMERIC(12,2) NOT NULL,
    total_inr NUMERIC(12,2) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'ISSUED',
    issued_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at TIMESTAMPTZ NULL,
    CONSTRAINT chk_invoice_status CHECK (status IN ('ISSUED', 'PAID', 'VOID'))
);

CREATE TABLE payment_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id UUID NOT NULL REFERENCES invoices (id) ON DELETE RESTRICT,
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    amount_inr NUMERIC(12,2) NOT NULL,
    payment_mode VARCHAR(32) NOT NULL,
    payment_state VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(120) NULL,
    recorded_by UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_payment_state CHECK (payment_state IN ('PENDING', 'SIMULATED', 'VERIFIED', 'FAILED'))
);
