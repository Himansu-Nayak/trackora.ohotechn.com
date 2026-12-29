-- Trackora Phase 15.0: Commercial SaaS Transformation
-- Backward-compatible migration for 10-day free trials, minor currency units (paise),
-- GST invoice snapshots, gateway abstraction, trial history, and subscription audit logs.

ALTER TABLE subscription_plans
    ADD COLUMN IF NOT EXISTS base_price_paise BIGINT,
    ADD COLUMN IF NOT EXISTS duration_days INTEGER,
    ADD COLUMN IF NOT EXISTS trial_days INTEGER NOT NULL DEFAULT 10,
    ADD COLUMN IF NOT EXISTS description TEXT,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

UPDATE subscription_plans
SET base_price_paise = ROUND(base_price_inr * 100)::BIGINT,
    duration_days = total_validity_years * 365
WHERE base_price_paise IS NULL OR duration_days IS NULL;

INSERT INTO subscription_plans (
    code, name, base_price_inr, base_price_paise, gst_rate_pct,
    paid_years, bonus_years, total_validity_years, duration_days,
    trial_days, antivirus_included, max_users, max_devices, is_active, description
)
VALUES (
    'TRIAL_10D',
    '10-Day Enterprise Trial',
    0.00,
    0,
    18.00,
    0,
    0,
    0,
    10,
    10,
    TRUE,
    25,
    50,
    FALSE,
    'Full 10-day Trackora Enterprise trial with in-built antivirus protection. No card required.'
)
ON CONFLICT (code) DO NOTHING;

ALTER TABLE organisation_subscriptions
    DROP CONSTRAINT IF EXISTS chk_org_sub_status;

ALTER TABLE organisation_subscriptions
    ADD CONSTRAINT chk_org_sub_status
    CHECK (status IN (
        'TRIAL', 'PENDING_PAYMENT', 'ACTIVE', 'PAST_DUE',
        'EXPIRED', 'SUSPENDED', 'CANCELLED', 'REFUNDED'
    ));

ALTER TABLE organisation_subscriptions
    ADD COLUMN IF NOT EXISTS trial_starts_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS trial_ends_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS payment_reference VARCHAR(128),
    ADD COLUMN IF NOT EXISTS suspension_reason TEXT,
    ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS grace_ends_at TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS idx_org_sub_status_expires
    ON organisation_subscriptions (status, expires_at);

CREATE INDEX IF NOT EXISTS idx_org_sub_trial_ends
    ON organisation_subscriptions (status, trial_ends_at);

DO $$
DECLARE
    c_name TEXT;
BEGIN
    FOR c_name IN
        SELECT conname
        FROM pg_constraint
        WHERE conrelid = 'payment_records'::regclass
          AND contype = 'c'
          AND pg_get_constraintdef(oid) ILIKE '%payment_state%'
    LOOP
        EXECUTE format('ALTER TABLE payment_records DROP CONSTRAINT %I', c_name);
    END LOOP;
END $$;

ALTER TABLE payment_records
    ADD CONSTRAINT chk_payment_record_state
    CHECK (payment_state IN (
        'CREATED', 'PENDING', 'SIMULATED', 'VERIFIED',
        'FAILED', 'CANCELLED', 'REFUNDED', 'PARTIALLY_REFUNDED'
    ));

ALTER TABLE payment_records
    ADD COLUMN IF NOT EXISTS amount_paise BIGINT,
    ADD COLUMN IF NOT EXISTS currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    ADD COLUMN IF NOT EXISTS gateway_name VARCHAR(40),
    ADD COLUMN IF NOT EXISTS gateway_order_id VARCHAR(120),
    ADD COLUMN IF NOT EXISTS gateway_payment_id VARCHAR(120),
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(120),
    ADD COLUMN IF NOT EXISTS failure_reason TEXT,
    ADD COLUMN IF NOT EXISTS refunded_paise BIGINT NOT NULL DEFAULT 0;

UPDATE payment_records
SET amount_paise = ROUND(amount_inr * 100)::BIGINT
WHERE amount_paise IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_payment_records_idempotency_key
    ON payment_records (idempotency_key)
    WHERE idempotency_key IS NOT NULL;

ALTER TABLE invoices
    ADD COLUMN IF NOT EXISTS subtotal_paise BIGINT,
    ADD COLUMN IF NOT EXISTS gst_paise BIGINT,
    ADD COLUMN IF NOT EXISTS total_paise BIGINT,
    ADD COLUMN IF NOT EXISTS cgst_paise BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS sgst_paise BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS igst_paise BIGINT NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS plan_code_snapshot VARCHAR(40),
    ADD COLUMN IF NOT EXISTS plan_name_snapshot VARCHAR(120),
    ADD COLUMN IF NOT EXISTS billing_org_name VARCHAR(200),
    ADD COLUMN IF NOT EXISTS billing_gstin VARCHAR(32),
    ADD COLUMN IF NOT EXISTS billing_address TEXT,
    ADD COLUMN IF NOT EXISTS place_of_supply VARCHAR(80),
    ADD COLUMN IF NOT EXISTS tax_type VARCHAR(16) NOT NULL DEFAULT 'IGST',
    ADD COLUMN IF NOT EXISTS currency VARCHAR(10) NOT NULL DEFAULT 'INR';

UPDATE invoices
SET subtotal_paise = ROUND(subtotal_inr * 100)::BIGINT,
    gst_paise = ROUND(gst_amount_inr * 100)::BIGINT,
    total_paise = ROUND(total_inr * 100)::BIGINT,
    igst_paise = ROUND(gst_amount_inr * 100)::BIGINT
WHERE subtotal_paise IS NULL;

CREATE TABLE IF NOT EXISTS trial_history (
    id                  UUID PRIMARY KEY,
    organisation_id     UUID NOT NULL UNIQUE REFERENCES organisations(id) ON DELETE CASCADE,
    normalized_email    VARCHAR(255) NOT NULL,
    normalized_org_name VARCHAR(255) NOT NULL,
    trial_starts_at     TIMESTAMPTZ NOT NULL,
    trial_ends_at       TIMESTAMPTZ NOT NULL,
    extended_days       INTEGER NOT NULL DEFAULT 0,
    extended_by         UUID,
    extension_reason    TEXT,
    status              VARCHAR(24) NOT NULL DEFAULT 'ACTIVE',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_trial_history_email ON trial_history (normalized_email);
CREATE INDEX IF NOT EXISTS idx_trial_history_org_name ON trial_history (normalized_org_name);

CREATE TABLE IF NOT EXISTS subscription_audit_logs (
    id              UUID PRIMARY KEY,
    organisation_id UUID NOT NULL REFERENCES organisations(id) ON DELETE CASCADE,
    subscription_id UUID REFERENCES organisation_subscriptions(id) ON DELETE SET NULL,
    previous_status VARCHAR(32),
    new_status      VARCHAR(32) NOT NULL,
    actor_id        UUID,
    actor_email     VARCHAR(255),
    reason          TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_sub_audit_org_created
    ON subscription_audit_logs (organisation_id, created_at DESC);

CREATE TABLE IF NOT EXISTS billing_notifications_sent (
    id                UUID PRIMARY KEY,
    organisation_id   UUID NOT NULL REFERENCES organisations(id) ON DELETE CASCADE,
    subscription_id   UUID REFERENCES organisation_subscriptions(id) ON DELETE SET NULL,
    notification_key  VARCHAR(160) NOT NULL UNIQUE,
    notification_type VARCHAR(64) NOT NULL,
    sent_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
