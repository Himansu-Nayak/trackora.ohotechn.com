CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_departments_org_code UNIQUE (organisation_id, code)
);

CREATE INDEX idx_departments_organisation_id ON departments (organisation_id);

CREATE TABLE employees (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    department_id UUID NULL REFERENCES departments (id) ON DELETE SET NULL,
    employee_code VARCHAR(40) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    job_title VARCHAR(120) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_employees_org_code UNIQUE (organisation_id, employee_code),
    CONSTRAINT chk_employees_status CHECK (status IN ('ACTIVE', 'ON_LEAVE', 'SUSPENDED', 'OFFBOARDED'))
);

CREATE INDEX idx_employees_organisation_id ON employees (organisation_id);
CREATE INDEX idx_employees_department_id ON employees (department_id);

CREATE TABLE devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    employee_id UUID NULL REFERENCES employees (id) ON DELETE SET NULL,
    device_name VARCHAR(120) NOT NULL,
    os_name VARCHAR(80) NOT NULL,
    agent_version VARCHAR(40) NOT NULL,
    security_status VARCHAR(32) NOT NULL DEFAULT 'HEALTHY',
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_devices_security_status CHECK (security_status IN ('HEALTHY', 'WARNING', 'ISOLATED', 'OFFLINE'))
);

CREATE INDEX idx_devices_organisation_id ON devices (organisation_id);
CREATE INDEX idx_devices_employee_id ON devices (employee_id);

CREATE TABLE activity_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    employee_id UUID NOT NULL REFERENCES employees (id) ON DELETE CASCADE,
    device_id UUID NULL REFERENCES devices (id) ON DELETE SET NULL,
    activity_type VARCHAR(40) NOT NULL,
    category VARCHAR(80) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    active_minutes INTEGER NOT NULL DEFAULT 0,
    ethical_score INTEGER NOT NULL DEFAULT 100,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_activity_active_minutes CHECK (active_minutes >= 0),
    CONSTRAINT chk_activity_ethical_score CHECK (ethical_score >= 0 AND ethical_score <= 100)
);

CREATE INDEX idx_activity_records_organisation_id ON activity_records (organisation_id);
CREATE INDEX idx_activity_records_employee_id ON activity_records (employee_id);
CREATE INDEX idx_activity_records_recorded_at ON activity_records (recorded_at DESC);

CREATE TABLE policy_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    name VARCHAR(150) NOT NULL,
    rule_type VARCHAR(40) NOT NULL,
    target_pattern VARCHAR(255) NOT NULL,
    action VARCHAR(32) NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_policy_rule_type CHECK (rule_type IN ('WEBSITE_BLOCK', 'KEYWORD_ALERT', 'APP_RESTRICTION', 'REPORT_DELIVERY')),
    CONSTRAINT chk_policy_action CHECK (action IN ('BLOCK', 'ALERT', 'LOG', 'NOTIFY'))
);

CREATE INDEX idx_policy_rules_organisation_id ON policy_rules (organisation_id);

CREATE TABLE security_incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    device_id UUID NULL REFERENCES devices (id) ON DELETE SET NULL,
    employee_id UUID NULL REFERENCES employees (id) ON DELETE SET NULL,
    severity VARCHAR(24) NOT NULL,
    category VARCHAR(60) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    detected_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_security_severity CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_security_status CHECK (status IN ('OPEN', 'INVESTIGATING', 'CONTAINED', 'RESOLVED'))
);

CREATE INDEX idx_security_incidents_organisation_id ON security_incidents (organisation_id);
CREATE INDEX idx_security_incidents_status ON security_incidents (status);

CREATE TABLE analytics_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organisation_id UUID NOT NULL REFERENCES organisations (id) ON DELETE RESTRICT,
    department_id UUID NULL REFERENCES departments (id) ON DELETE SET NULL,
    period_label VARCHAR(40) NOT NULL,
    productivity_index NUMERIC(5,2) NOT NULL,
    online_integrity_pct NUMERIC(5,2) NOT NULL,
    unethical_activity_ratio NUMERIC(5,2) NOT NULL,
    data_leakage_risk VARCHAR(24) NOT NULL,
    summary VARCHAR(600) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_analytics_risk CHECK (data_leakage_risk IN ('LOW', 'MODERATE', 'ELEVATED', 'HIGH'))
);

CREATE INDEX idx_analytics_snapshots_organisation_id ON analytics_snapshots (organisation_id);
