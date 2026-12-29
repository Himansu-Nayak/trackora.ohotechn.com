ALTER TABLE organisations
    DROP CONSTRAINT chk_organisations_status,
    ADD CONSTRAINT chk_organisations_status CHECK (
        status IN ('PENDING_VERIFICATION', 'PENDING_APPROVAL', 'ACTIVE', 'REJECTED', 'SUSPENDED', 'ARCHIVED')
    );

ALTER TABLE users
    DROP CONSTRAINT chk_users_status,
    ADD CONSTRAINT chk_users_status CHECK (
        status IN ('PENDING_VERIFICATION', 'PENDING_APPROVAL', 'ACTIVE', 'REJECTED', 'INVITED', 'SUSPENDED', 'DISABLED')
    );

CREATE TABLE email_otp_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NULL REFERENCES users (id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    purpose VARCHAR(40) NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_otp_purpose CHECK (purpose IN ('REGISTRATION_VERIFY', 'PASSWORD_RESET'))
);

CREATE INDEX idx_email_otp_email_purpose ON email_otp_tokens (LOWER(email), purpose, created_at DESC);

CREATE TABLE leads (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source VARCHAR(40) NOT NULL,
    organisation_name VARCHAR(150) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(40) NULL,
    plan_interest VARCHAR(80) NULL,
    message VARCHAR(1000) NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'NEW',
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE SET NULL,
    user_id UUID NULL REFERENCES users (id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_leads_source CHECK (source IN ('REGISTRATION', 'CONTACT_FORM', 'PRICING_INQUIRY')),
    CONSTRAINT chk_leads_status CHECK (
        status IN ('NEW', 'OTP_SENT', 'EMAIL_VERIFIED', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED', 'CONTACTED')
    )
);

CREATE INDEX idx_leads_created_at ON leads (created_at DESC);
CREATE INDEX idx_leads_email_lower ON leads (LOWER(email));
CREATE INDEX idx_leads_organisation_id ON leads (organisation_id);
