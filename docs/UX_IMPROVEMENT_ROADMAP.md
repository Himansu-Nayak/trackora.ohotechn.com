# TRACKORA — UX Improvement Roadmap

This roadmap sequences frontend improvements one small, verifiable step at a time, aligned with backend Phase Acceptance Gates.

---

## Stage 1 — Design System Tokens & Module 01 Alignment
1. Add `JetBrains_Mono` (`--font-jetbrains-mono`) to `layout.tsx` and define the CSS custom properties from `docs/DESIGN_SYSTEM.md` in `globals.css`.
2. Fix WCAG 2.2 AA contrast and minimum `12px` label sizes in `globals.css`, add `@media (prefers-reduced-motion: reduce)`, and add a `SkipLink` component.
3. Fix `frontend/src/app/modules/activity/activity.module.css` and `page.tsx`: remove `Arial` override, implement missing CSS classes (`cardTop`, `cardArrow`, `cardFooter`, `featureCount`, `heroDivider`, `previewLabel`), align Module 01 accent to `#E94F54`, and fix `:focus-visible` and contrast.

## Stage 2 — Shared Layout Components & Remaining Module Overviews
4. Extract `PublicHeader` and `PublicFooter` into `frontend/src/app/components/layout/`.
5. Build a shared `ModuleOverview` component and implement Module 02 (`/modules/controls`, `#268FE0`), Module 03 (`/modules/red-alert`, `#A34BBB`), and Module 04 (`/modules/analytics`, `#E99B25`) overview pages with CSS Modules.

## Stage 3 — Public Website Routes & Auth Pages
6. Build `/login` and `/register` (Organisation Registration) pages with accessible form validation, inline error states, and CSRF/session-cookie integration once backend Phase 6 (Authentication) is ready.
7. Add remaining public pages (`/pricing`, `/security`, `/privacy`, `/about`, `/contact`) using shared editorial layout and optimised local photography.

## Stage 4 — Authenticated SaaS Workspace Shell
8. Build `frontend/src/app/dashboard/layout.tsx` with `AppSidebar`, `OrgSwitcher`, `Breadcrumbs`, `AppTopbar` (search, notifications, user profile menu), and responsive mobile drawer.
9. Build the Organisation Dashboard overview (`/dashboard`) with KPI summary cards, active policy/alert status, and empty/loading/error states.

## Stage 5 — Interactive Module Workspaces (Backed by Real APIs)
10. **Module 01 (`/dashboard/activity`):** Work session timeline, attendance table with filters/pagination, approved snapshots/records drawer, and employee self-access view.
11. **Module 02 (`/dashboard/controls`):** Website allowlist/blocklist manager, application policy rules, department assignments, and exception approval queue.
12. **Module 03 (`/dashboard/red-alert`):** Alert centre, security incident workflow (assign/resolve), managed device security status, and audit log viewer.
13. **Module 04 (`/dashboard/analytics`):** Explainable workforce trend charts (explicitly separating measured data from inferred observations), workload distribution, and exportable reports.
14. **Governance & Billing (`/dashboard/settings`, `/dashboard/privacy`, `/dashboard/billing`):** Retention controls, data access/correction requests, and subscription plan management.
