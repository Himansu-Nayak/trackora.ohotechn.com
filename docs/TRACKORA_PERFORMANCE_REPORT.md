# TRACKORA — PERFORMANCE AUDIT & OPTIMIZATION REPORT

**Date:** 2026-12-29  
**Branch:** `feature/saas-foundation`  
**Status:** `PASS` (Measured before/after across PostgreSQL 17.8, Spring Boot backend, and Next.js 16.5.3 frontend)

---

## 1. Baseline Measurements (Before Optimization)

### 1.1 PostgreSQL 17.8 (`127.0.0.1:55432`, `trackora_phase13_test`)
- `software_license_keys` (`WHERE product_id = ... AND status = 'AVAILABLE' ORDER BY created_at LIMIT 1`): `Index Scan using idx_sw_license_alloc` (`0.334 ms`) — already indexed.
- `software_orders` (`WHERE organisation_id = ... ORDER BY created_at DESC`): `Index Scan using idx_sw_orders_org_created` (`0.285 ms`) — already indexed.
- `software_license_deliveries` (`WHERE status IN ('PENDING','RETRY_PENDING') ORDER BY created_at ASC`): **`Seq Scan` + `Sort`** (`0.785 ms`).

### 1.2 Backend Code Bottlenecks Discovered
1. `PlatformAnalyticsController.getAnalytics`: called `organisationRepository.findAll()` twice and `invoiceRepository.findAll()` once, loading entire tables into JVM memory just to compute counts and `PAID` invoice sums.
2. `AdminSoftwareStoreController.getSummary`: called `catalogueService.listAllProductsAdmin()`, `orderRepository.findAllByOrderByCreatedAtDesc()`, and `deliveryRepository.findAllByOrderByCreatedAtDesc()`, loading entire tables into memory to count statuses.
3. `AdminSoftwareStoreController` list endpoints (`listLicensesMasked`, `listOrders`, `listDeliveries`, `listAuditEvents`): returned unbounded `List<...>` without pagination.
4. `application.properties`: HTTP gzip compression was disabled; `software_products` public catalogue was queried on every request without caching.

### 1.3 Frontend Production Bundle & Timings (`next start` on `127.0.0.1:3199`)
- Total `.next/static/chunks/*.js`: `35` chunks, `960.08 KB` (`APP_TSX_TOTAL=75`, `USE_CLIENT_FILES=6` — clean Server/Client split).
- Route timings (`1440x900`):
  - `/`: `ttfbMs=38`, `dclMs=445`, `loadMs=445`, `fcpMs=380`, `transferKB=15`
  - `/pricing`: `ttfbMs=27`, `dclMs=65`, `loadMs=114`, `transferKB=8`
  - `/login`: `ttfbMs=89`, `dclMs=157`, `loadMs=184`, `transferKB=5`
  - `/dashboard/software`: `ttfbMs=50`, `dclMs=113`, `loadMs=116`, `fcpMs=116`, `transferKB=6`
  - `/admin/software`: `ttfbMs=149`, `dclMs=183`, `loadMs=228`, `fcpMs=216`, `transferKB=4`

---

## 2. Optimizations Implemented

1. **PostgreSQL Indexes (`V17__phase23_performance_indexes.sql`):**
   - `idx_sw_deliveries_status_created` on `software_license_deliveries (status, created_at)`
   - `idx_organisations_status` on `organisations (status)`
   - `idx_invoices_status` on `invoices (status)`
   - `idx_sw_products_sales_created` on `software_products (sales_status, created_at DESC)`
   - `idx_sw_audit_created` on `software_audit_events (created_at DESC)`
2. **SQL Aggregations & Bounded Pagination:**
   - `OrganisationRepository.countByStatus(...)` + `InvoiceRepository.sumPaidTotalInr()` wired into `PlatformAnalyticsController`.
   - `SoftwareProductRepository.countBySalesStatus(...)`, `SoftwareOrderRepository.countByStatus(...)`, `SoftwareLicenseDeliveryRepository.countByStatus(...)` wired into `AdminSoftwareStoreController.getSummary()`.
   - Bounded `PageRequest` pagination (`page=0, size=100`, max `500`) added to `listLicensesMasked`, `listOrders`, `listDeliveries`, `listAuditEvents`.
3. **HTTP Compression & Safe Public Caching:**
   - Enabled `server.compression.enabled=true` (`min-response-size=1024`) in `application.properties`.
   - Added `CacheConfig` (`ConcurrentMapCacheManager("storeCatalogue")`) + `@Cacheable("storeCatalogue")` on `SoftwareCatalogueService.listPublicPublishedProducts()` with `@CacheEvict` on authorization/plan/product/installer publish mutations. Private tenant/financial/license data remains uncached.

---

## 3. Before / After Measurements & Regression Results

- **`software_license_deliveries` query (`EXPLAIN ANALYZE`):**
  - Before: `Seq Scan`, `0.785 ms`
  - After (`V17`): `Bitmap Index Scan on idx_sw_deliveries_status_created`, `0.104 ms`
- **Backend (`.\mvnw.cmd test` against isolated PostgreSQL 17.8):** `146` tests run, `146` passed, `0` failures, `0` errors, `0` skipped (`TrackoraApiApplicationTests` `1/1`, `TrackoraPostgresIntegrationTest` `6/6`, `SoftwareStoreServiceTest` `19/19`).
- **Frontend (`tsc --noEmit`, `eslint`, `next build`):** `PASS` (`49/49` static routes).
- **Playwright (`npx playwright test --reporter=list`):** `5/5` UI specs passed (`e2e/trackora.spec.ts`) + `2/2` live backend specs passed (`E2E_LIVE_BACKEND=1`, `e2e/backend-journey.spec.ts`, `12.5s`).
- **Secret Scan (`.\scripts\scan_secrets.ps1`):** `PASS` (`0` secrets detected).

---

## 4. Live API Concurrency Benchmarks (`1`, `10`, `25` Concurrent Clients)

Executed against live Spring Boot `4.2.1` + isolated PostgreSQL `17.8` (`127.0.0.1:8080`, HTTP keep-alive):

| Endpoint | Expected Status | Concurrency | Requests | Throughput (req/s) | p50 (ms) | p95 (ms) | p99 (ms) | Error Rate |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| `GET /api/v1/store/products` (cached) | `200` | `1` | `50` | `93.8` | `9.82` | `18.19` | `20.37` | `0%` |
| `GET /api/v1/store/products` (cached) | `200` | `10` | `150` | `159.5` | `51.83` | `167.47` | `199.24` | `0%` |
| `GET /api/v1/store/products` (cached) | `200` | `25` | `150` | `314.6` | `63.69` | `173.37` | `194.91` | `0%` |
| `GET /api/v1/billing/plans` (PG query) | `200` | `1` | `50` | `80.8` | `10.93` | `20.65` | `30.66` | `0%` |
| `GET /api/v1/billing/plans` (PG query) | `200` | `10` | `150` | `164.3` | `58.02` | `96.95` | `120.76` | `0%` |
| `GET /api/v1/billing/plans` (PG query) | `200` | `25` | `150` | `245.8` | `97.19` | `167.89` | `201.08` | `0%` |
| `GET /api/v1/billing/subscriptions` (auth gate) | `401` | `1` | `50` | `250.5` | `3.44` | `4.88` | `23.98` | `0%` |
| `GET /api/v1/billing/subscriptions` (auth gate) | `401` | `10` | `150` | `566.8` | `17.42` | `39.84` | `47.35` | `0%` |
| `GET /api/v1/billing/subscriptions` (auth gate) | `401` | `25` | `150` | `863.9` | `24.14` | `62.25` | `70.20` | `0%` |
| `GET /api/v1/admin/software/summary` (auth gate) | `401` | `1` | `50` | `256.0` | `3.27` | `7.15` | `10.07` | `0%` |
| `GET /api/v1/admin/software/summary` (auth gate) | `401` | `10` | `150` | `757.5` | `10.68` | `28.07` | `38.41` | `0%` |
| `GET /api/v1/admin/software/summary` (auth gate) | `401` | `25` | `150` | `889.8` | `23.44` | `49.39` | `65.64` | `0%` |

---

## 5. Authenticated Concurrency Benchmarks (`1`, `10`, `25` Concurrent Clients)

Executed against live Spring Boot `4.2.1` + isolated PostgreSQL `17.8` (`127.0.0.1:8080`, `trackora_phase13_test`) using real JWT tokens for `ORG_ADMIN` (Org A), `EMPLOYEE` (Org A), `ORG_ADMIN` (Org B), and `PLATFORM_SUPER_ADMIN`:
- **Tenant Isolation & RBAC Verification:** `Org A -> Org B invoice PDF = 404`, `EMPLOYEE -> /api/v1/admin/analytics = 401`, `licenses?page=0&size=20` (`20` rows) & `page=1&size=20` (`20` rows).
- **Error Rate:** `0%` across all `2,975` authenticated requests (`17` endpoints × `c=1, 10, 25`).

| Endpoint | c=1 rps / p50 (ms) | c=10 rps / p50 (ms) | c=25 rps / p50 / p95 / p99 (ms) | Avg Bytes | Err |
|---|---:|---:|---:|---:|---:|
| `GET /api/v1/dashboard/summary` | `71.4` / `13.30` | `128.2` / `40.06` | `193.3` / `86.42` / `292.15` / `366.01` | `131` | `0%` |
| `GET /api/v1/modules/analytics` | `98.2` / `9.62` | `384.9` / `21.91` | `451.2` / `56.97` / `98.12` / `108.25` | `2` | `0%` |
| `GET /api/v1/organisation/profile` | `119.6` / `7.12` | `441.0` / `22.23` | `574.3` / `33.91` / `73.83` / `98.89` | `308` | `0%` |
| `GET /api/v1/organisation/staff` | `138.9` / `7.61` | `406.4` / `19.91` | `547.1` / `43.80` / `67.81` / `100.62` | `370` | `0%` |
| `GET /api/v1/billing/invoices` | `154.8` / `5.74` | `469.1` / `17.20` | `436.7` / `53.53` / `137.63` / `166.44` | `803` | `0%` |
| `GET /api/v1/billing/invoices/{id}/pdf` | `99.8` / `9.77` | `385.8` / `22.46` | `494.5` / `54.41` / `86.68` / `114.11` | `1,845` | `0%` |
| `GET /api/v1/billing/entitlement` | `99.2` / `9.29` | `333.3` / `27.19` | `363.0` / `62.99` / `130.82` / `188.79` | `374` | `0%` |
| `GET /api/v1/billing/subscriptions` | `135.2` / `7.23` | `574.2` / `14.99` | `584.2` / `40.16` / `76.17` / `95.30` | `480` | `0%` |
| `GET /api/v1/billing/plans` | `167.5` / `5.68` | `662.1` / `12.61` | `655.9` / `35.86` / `64.75` / `87.01` | `739` | `0%` |
| `GET /api/v1/admin/analytics` | `71.8` / `11.05` | `231.4` / `39.24` | `212.9` / `94.11` / `156.75` / `217.66` | `274` | `0%` |
| `GET /api/v1/admin/approvals` | `49.8` / `19.16` | `191.1` / `48.73` | `204.4` / `117.27` / `239.46` / `303.16` | `9,467` | `0%` |
| `GET /api/v1/admin/billing/revenue` | `86.3` / `8.76` | `464.9` / `18.09` | `416.6` / `53.10` / `111.63` / `122.92` | `217` | `0%` |
| `GET /api/v1/admin/software/summary` | `44.9` / `16.51` | `283.2` / `36.21` | `384.9` / `65.88` / `102.11` / `136.83` | `208` | `0%` |
| `GET /api/v1/admin/software/licenses?page=0&size=20` | `119.1` / `7.67` | `530.7` / `17.67` | `605.0` / `41.41` / `70.63` / `75.63` | `4,741` | `0%` |
| `GET /api/v1/admin/software/orders?page=0&size=20` | `180.4` / `5.18` | `645.9` / `12.98` | `544.2` / `42.53` / `69.10` / `94.24` | `2` | `0%` |
| `GET /api/v1/admin/software/deliveries?page=0&size=20` | `186.2` / `5.04` | `690.7` / `12.77` | `641.8` / `42.80` / `58.75` / `71.46` | `2` | `0%` |
| `GET /api/v1/admin/software/audit-events?page=0&size=20` | `160.2` / `5.34` | `851.2` / `10.82` | `765.5` / `30.06` / `56.77` / `61.91` | `2` | `0%` |

---

## 6. Architecture, Caching & Topology Verification

- **Pagination & Frontend Compatibility:** `AdminSoftwareStoreController` endpoints (`listLicensesMasked`, `listOrders`, `listDeliveries`, `listAuditEvents`) use `@RequestParam(defaultValue = "0") int page` and `@RequestParam(defaultValue = "100") int size` (capped at `500`) while returning JSON arrays (`List<...>`), preserving full backward compatibility with `frontend/src/app/admin/software/page.tsx`.
- **Cache Invalidation & Tenant Isolation:** `@Cacheable("storeCatalogue")` applies exclusively to public `SoftwareCatalogueService.listPublicPublishedProducts()`, and `@CacheEvict(value = "storeCatalogue", allEntries = true)` clears it on `approveAuthorization`, `createPlan`, `publishProduct`, and `SoftwareInstallerService.approveAndPublishInstaller`. Private financial, billing, subscription, and license endpoints remain strictly uncached and tenant-isolated.
- **Deployment Topology Fit:** `ConcurrentMapCacheManager` is appropriate for Trackora's single-node Hostinger VPS topology (`1` Spring Boot JVM process) without Redis overhead; if horizontally scaled to multiple backend instances in the future, switch `CacheManager` to Redis/distributed cache.

## 6. Remaining External / Non-Local Bottlenecks

- Production Hostinger VPS / Nginx TLS edge latency under live internet traffic cannot be measured locally.
