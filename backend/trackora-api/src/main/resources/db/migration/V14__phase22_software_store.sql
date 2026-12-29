-- Trackora Phase 22: Software Store, Reseller Authorization, Encrypted License Inventory,
-- Cashfree Fulfilment, Private Installers & Software Subscriptions.
-- Forward-only migration; completely separate from Trackora SaaS subscriptions.

CREATE TABLE IF NOT EXISTS software_distribution_authorizations (
    id                  UUID PRIMARY KEY,
    vendor_name         VARCHAR(200) NOT NULL,
    distributor_name    VARCHAR(200) NOT NULL,
    document_reference  VARCHAR(200),
    permitted_products  TEXT,
    permitted_channels  VARCHAR(200),
    territory           VARCHAR(120),
    status              VARCHAR(32) NOT NULL DEFAULT 'PENDING_REVIEW'
                        CHECK (status IN ('UNKNOWN','PENDING_REVIEW','APPROVED','REJECTED','EXPIRED')),
    valid_from          TIMESTAMPTZ,
    valid_until         TIMESTAMPTZ,
    approved_by         UUID,
    approved_at         TIMESTAMPTZ,
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_products (
    id                  UUID PRIMARY KEY,
    code                VARCHAR(64) NOT NULL UNIQUE,
    name                VARCHAR(200) NOT NULL,
    product_family      VARCHAR(120),
    vendor_name         VARCHAR(200) NOT NULL,
    operating_system    VARCHAR(80),
    license_type        VARCHAR(64),
    description         TEXT,
    install_guide       TEXT,
    support_policy      TEXT,
    authorization_id    UUID REFERENCES software_distribution_authorizations(id) ON DELETE SET NULL,
    sales_status        VARCHAR(32) NOT NULL DEFAULT 'DRAFT'
                        CHECK (sales_status IN ('DRAFT','DISABLED','PUBLISHED','RETIRED')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_product_variants (
    id                  UUID PRIMARY KEY,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE CASCADE,
    code                VARCHAR(64) NOT NULL,
    name                VARCHAR(160) NOT NULL,
    version             VARCHAR(64),
    edition             VARCHAR(80),
    operating_system    VARCHAR(80),
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (product_id, code)
);

CREATE TABLE IF NOT EXISTS software_subscription_plans (
    id                  UUID PRIMARY KEY,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE CASCADE,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    code                VARCHAR(64) NOT NULL UNIQUE,
    name                VARCHAR(160) NOT NULL,
    billing_model       VARCHAR(32) NOT NULL DEFAULT 'PREPAID_TERM'
                        CHECK (billing_model IN ('PREPAID_TERM','ONE_TIME')),
    duration_days       INTEGER NOT NULL CHECK (duration_days > 0),
    start_policy        VARCHAR(32) NOT NULL DEFAULT 'FROM_PURCHASE'
                        CHECK (start_policy IN ('FROM_PURCHASE','FROM_FIRST_ACTIVATION','VENDOR_DEFINED','MANUAL')),
    base_price_paise    BIGINT NOT NULL CHECK (base_price_paise >= 0),
    gst_rate_pct        NUMERIC(5, 2) NOT NULL DEFAULT 18.00,
    currency            VARCHAR(10) NOT NULL DEFAULT 'INR',
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_installers (
    id                  UUID PRIMARY KEY,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE CASCADE,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    version             VARCHAR(64) NOT NULL,
    filename            VARCHAR(255) NOT NULL,
    file_size_bytes     BIGINT NOT NULL CHECK (file_size_bytes > 0),
    mime_type           VARCHAR(120) NOT NULL,
    sha256_checksum     VARCHAR(64) NOT NULL,
    signature_status    VARCHAR(32) NOT NULL DEFAULT 'UNVERIFIED',
    malware_scan_status VARCHAR(32) NOT NULL DEFAULT 'SCAN_PENDING',
    approval_status     VARCHAR(32) NOT NULL DEFAULT 'UPLOADED'
                        CHECK (approval_status IN ('UPLOADED','QUARANTINED','SCAN_PENDING','CLEAN','REJECTED','APPROVED','PUBLISHED','RETIRED')),
    storage_reference   VARCHAR(500) NOT NULL,
    publisher_identity  VARCHAR(200),
    approved_by         UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_license_import_batches (
    id                  UUID PRIMARY KEY,
    filename            VARCHAR(255) NOT NULL,
    uploaded_by         UUID NOT NULL,
    dry_run             BOOLEAN NOT NULL DEFAULT TRUE,
    total_rows          INTEGER NOT NULL DEFAULT 0,
    imported_count      INTEGER NOT NULL DEFAULT 0,
    duplicate_count     INTEGER NOT NULL DEFAULT 0,
    quarantined_count   INTEGER NOT NULL DEFAULT 0,
    invalid_count       INTEGER NOT NULL DEFAULT 0,
    status              VARCHAR(32) NOT NULL DEFAULT 'PREVIEWED'
                        CHECK (status IN ('PREVIEWED','CONFIRMED','CANCELLED','FAILED')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_license_keys (
    id                  UUID PRIMARY KEY,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE RESTRICT,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    plan_id             UUID REFERENCES software_subscription_plans(id) ON DELETE SET NULL,
    import_batch_id     UUID REFERENCES software_license_import_batches(id) ON DELETE SET NULL,
    encrypted_key       TEXT NOT NULL,
    key_version         INTEGER NOT NULL DEFAULT 1,
    hmac_fingerprint    VARCHAR(128) NOT NULL UNIQUE,
    masked_key          VARCHAR(64) NOT NULL,
    last4               VARCHAR(8),
    status              VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE'
                        CHECK (status IN ('AVAILABLE','RESERVED','ASSIGNED','ACTIVATED','EXPIRED','REVOKED','QUARANTINED','INVALID')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_sw_license_alloc
    ON software_license_keys (product_id, status, created_at);

CREATE TABLE IF NOT EXISTS software_orders (
    id                  UUID PRIMARY KEY,
    order_number        VARCHAR(48) NOT NULL UNIQUE,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    buyer_user_id       UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    invoice_id          UUID REFERENCES invoices(id) ON DELETE SET NULL,
    gateway_order_id    VARCHAR(120) UNIQUE,
    gateway_payment_id  VARCHAR(120),
    subtotal_paise      BIGINT NOT NULL,
    gst_paise           BIGINT NOT NULL,
    total_paise         BIGINT NOT NULL,
    currency            VARCHAR(10) NOT NULL DEFAULT 'INR',
    status              VARCHAR(32) NOT NULL DEFAULT 'CREATED'
                        CHECK (status IN ('CREATED','PENDING_PAYMENT','PAID','FULFILLMENT_PENDING','FULFILLED','OUT_OF_STOCK','REFUND_PENDING','CANCELLED','FAILED')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_sw_orders_org_created
    ON software_orders (organisation_id, created_at DESC);

CREATE TABLE IF NOT EXISTS software_order_items (
    id                  UUID PRIMARY KEY,
    order_id            UUID NOT NULL REFERENCES software_orders(id) ON DELETE CASCADE,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE RESTRICT,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    plan_id             UUID NOT NULL REFERENCES software_subscription_plans(id) ON DELETE RESTRICT,
    quantity            INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
    unit_price_paise    BIGINT NOT NULL,
    gst_rate_pct        NUMERIC(5, 2) NOT NULL,
    total_paise         BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS software_license_assignments (
    id                  UUID PRIMARY KEY,
    order_id            UUID NOT NULL REFERENCES software_orders(id) ON DELETE RESTRICT,
    order_item_id       UUID NOT NULL UNIQUE REFERENCES software_order_items(id) ON DELETE RESTRICT,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE RESTRICT,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    license_key_id      UUID NOT NULL UNIQUE REFERENCES software_license_keys(id) ON DELETE RESTRICT,
    assigned_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at          TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS software_subscriptions (
    id                  UUID PRIMARY KEY,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    product_id          UUID NOT NULL REFERENCES software_products(id) ON DELETE RESTRICT,
    variant_id          UUID REFERENCES software_product_variants(id) ON DELETE SET NULL,
    plan_id             UUID NOT NULL REFERENCES software_subscription_plans(id) ON DELETE RESTRICT,
    assignment_id       UUID REFERENCES software_license_assignments(id) ON DELETE SET NULL,
    order_id            UUID REFERENCES software_orders(id) ON DELETE SET NULL,
    status              VARCHAR(24) NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING','ACTIVE','EXPIRED','SUSPENDED','CANCELLED','REFUNDED')),
    starts_at           TIMESTAMPTZ,
    expires_at          TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_license_activations (
    id                  UUID PRIMARY KEY,
    assignment_id       UUID NOT NULL REFERENCES software_license_assignments(id) ON DELETE CASCADE,
    provider_name       VARCHAR(80) NOT NULL,
    activation_status   VARCHAR(32) NOT NULL DEFAULT 'UNSUPPORTED'
                        CHECK (activation_status IN ('NOT_VERIFIED','ACTIVATION_PENDING','ACTIVATED','ACTIVATION_FAILED','EXPIRED','REVOKED','UNSUPPORTED')),
    vendor_reference    VARCHAR(200),
    last_checked_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    message             TEXT
);

CREATE TABLE IF NOT EXISTS software_download_tokens (
    id                  UUID PRIMARY KEY,
    token               VARCHAR(128) NOT NULL UNIQUE,
    installer_id        UUID NOT NULL REFERENCES software_installers(id) ON DELETE CASCADE,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    user_id             UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    expires_at          TIMESTAMPTZ NOT NULL,
    used_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_license_deliveries (
    id                  UUID PRIMARY KEY,
    order_id            UUID NOT NULL UNIQUE REFERENCES software_orders(id) ON DELETE CASCADE,
    organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
    recipient_email     VARCHAR(255) NOT NULL,
    status              VARCHAR(24) NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING','PROCESSING','SENT','FAILED','RETRY_PENDING','CANCELLED')),
    attempt_count       INTEGER NOT NULL DEFAULT 0,
    last_error          TEXT,
    next_retry_at       TIMESTAMPTZ,
    sent_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS software_audit_events (
    id                  UUID PRIMARY KEY,
    organisation_id     UUID,
    actor_user_id       UUID,
    actor_email         VARCHAR(255),
    event_type          VARCHAR(64) NOT NULL,
    target_type         VARCHAR(64) NOT NULL,
    target_id           VARCHAR(120) NOT NULL,
    detail              TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
