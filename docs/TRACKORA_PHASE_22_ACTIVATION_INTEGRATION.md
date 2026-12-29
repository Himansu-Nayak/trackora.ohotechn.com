# TRACKORA — PHASE 22 ACTIVATION INTEGRATION
- **Implementation:** `LicenseActivationProvider` + `UnsupportedVendorActivationProvider` + `SoftwareLicenseActivation`.
- **Truthful Behaviour:** Because no vendor activation/revocation API is confirmed, `UnsupportedVendorActivationProvider` returns `UNSUPPORTED` for activation and `REVOCATION_UNSUPPORTED` on refunds, never fabricating vendor activation or revocation success.
