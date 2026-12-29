# TRACKORA — PHASE 22 ADMIN DASHBOARD
- **Route:** `frontend/src/app/admin/software/page.tsx` (`/admin/software`)
- **Features:** Summary metrics (`publishedProducts/totalProducts`, `availableLicenses`, `assignedLicenses`, `quarantinedLicenses`, `outOfStockOrders`), CSV Dry-Run & Encrypted Import UI, and Software Store Orders table.
- **Backend RBAC:** All `/api/v1/admin/software/**` endpoints enforce `PLATFORM_SUPER_ADMIN`.
- **Navigation:** Linked in `AppShell.tsx` (`Admin Software`).
