-- Trackora Phase 22.1: Installer Scan Provider & Certificate Metadata
ALTER TABLE software_installers
    ADD COLUMN IF NOT EXISTS scan_provider VARCHAR(80),
    ADD COLUMN IF NOT EXISTS certificate_info TEXT,
    ADD COLUMN IF NOT EXISTS scanned_at TIMESTAMPTZ;
