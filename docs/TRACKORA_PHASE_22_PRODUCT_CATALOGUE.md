# TRACKORA — PHASE 22 PRODUCT CATALOGUE
- **Implementation:** `SoftwareCatalogueService`, `SoftwareProduct`, `SoftwareProductVariant` (supports `Main Installable`, `Transfer`, `Sharing`, `Uploading`), `SoftwareSubscriptionPlan`, `SoftwareDistributionAuthorization`.
- **Publication Gate:** `publishProduct` blocks public sales unless `SoftwareDistributionAuthorization` is `APPROVED` (within `validFrom`/`validUntil`), at least one active plan exists, and at least one `PUBLISHED` installer exists.
- **Public API:** `GET /api/v1/store/products` returns only `PUBLISHED` & distribution-approved items.
