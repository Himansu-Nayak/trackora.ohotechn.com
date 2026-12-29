# TRACKORA — PHASE 22 INSTALLER STORAGE
- **Implementation:** `SoftwareInstallerService` stores `.msi` / `.exe` binaries in private storage (`trackora.store.installer-storage-dir` / `${user.home}/.trackora-private-installers`), outside `frontend/public`.
- **Validation & Security:** Validates OLE2 (`D0 CF 11 E0`) / MZ binary headers, computes SHA-256 checksum, requires `CLEAN` scan + `PUBLISHED` status, prevents path traversal, and enforces 15-minute single-use `SoftwareDownloadToken` bound to the licensed organisation.
