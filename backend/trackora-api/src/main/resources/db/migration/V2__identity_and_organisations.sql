CREATE TABLE organisations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_organisations_slug UNIQUE (slug),
    CONSTRAINT chk_organisations_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'ARCHIVED'))
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(40) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_users_role CHECK (
        role IN (
            'PLATFORM_SUPER_ADMIN',
            'ORG_ADMIN',
            'HR_ADMIN',
            'SECURITY_ADMIN',
            'DEPARTMENT_MANAGER',
            'EMPLOYEE'
        )
    ),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INVITED', 'SUSPENDED', 'DISABLED')),
    CONSTRAINT chk_users_tenant_ownership CHECK (
        (role = 'PLATFORM_SUPER_ADMIN' AND organisation_id IS NULL)
        OR (role <> 'PLATFORM_SUPER_ADMIN' AND organisation_id IS NOT NULL)
    )
);

CREATE UNIQUE INDEX uq_users_email_lower ON users (LOWER(email));
CREATE INDEX idx_users_organisation_id ON users (organisation_id);
