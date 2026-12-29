-- Trackora Phase 22.8: Installer MANUAL_REVIEW status and duplicate-binary filename aliases
DO $$
DECLARE
    constraint_name TEXT;
BEGIN
    SELECT c.conname INTO constraint_name
    FROM pg_constraint c
    JOIN pg_class t ON c.conrelid = t.oid
    WHERE t.relname = 'software_installers'
      AND c.contype = 'c'
      AND pg_get_constraintdef(c.oid) LIKE '%approval_status%';

    IF constraint_name IS NOT NULL THEN
        EXECUTE format('ALTER TABLE software_installers DROP CONSTRAINT %I', constraint_name);
    END IF;
END $$;

ALTER TABLE software_installers
    ADD CONSTRAINT software_installers_approval_status_check
    CHECK (approval_status IN ('UPLOADED','QUARANTINED','SCAN_PENDING','CLEAN','MANUAL_REVIEW','REJECTED','APPROVED','PUBLISHED','RETIRED'));

ALTER TABLE software_installers
    ADD COLUMN IF NOT EXISTS filename_aliases TEXT NOT NULL DEFAULT '[]';

CREATE INDEX IF NOT EXISTS idx_sw_installer_product_sha256
    ON software_installers (product_id, sha256_checksum);
