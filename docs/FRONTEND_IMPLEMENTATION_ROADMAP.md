# TRACKORA — Frontend Implementation Roadmap

Aligned to the current verified baseline (`32` static routes building cleanly) and executed **one small, verifiable task at a time**:

1. **PHASE 01 — Full Frontend Audit** *(Completed — Audit Only)*
2. **PHASE 02 — Design Token & `@theme` Unification:** Bind `Space Grotesk`, `Inter`, and `JetBrains Mono` + brand/module tokens in Tailwind v4 `@theme` (`globals.css`), and unify `/modules/activity` onto `ModuleOverview`.
3. **PHASE 03 — Homepage Hero Product Demonstration:** Upgrade `/` hero visual into an authentic, compact Trackora workspace preview (`DEMO`: mini sidebar, activity chart, recent table, RED ALERT status).
4. **PHASE 04 — Distinct Storytelling Previews:** Upgrade the 4 alternating homepage storytelling bands with unique, module-specific UI previews.
5. **PHASE 05 — Complete Public Routes & Navigation:** Add `/resources`, `/workforce-activity`, `/policy-controls`, and `/analytics`, and add `Resources` to `PublicHeader` & `PublicFooter`.
6. **PHASE 06 — Curated Local Photography (`public/images/`):** Add optimised local enterprise workplace photography via `next/image` where it strengthens storytelling.
7. **PHASE 07 — Interactive Modals, Drawers & CRUD Previews:** Add employee detail drawer, policy rule creation preview modal, and evidence preview dialog in `/dashboard/*`.
8. **PHASE 08 — Responsive, Accessibility & Visual QA (`360px`–`1920px`):** Run Playwright + browser screenshot reviews across all breakpoints and states, and document in `docs/FRONTEND_TESTING_REPORT.md`.
