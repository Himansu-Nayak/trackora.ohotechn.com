# TRACKORA — Full Frontend Audit (PHASE 01)

**Audit Date:** 2026-12-25  
**Scope:** Read-only inspection of `frontend/` (`Next.js 16.5.3`, `React 19.3.1`, `TypeScript`, `Tailwind CSS v4`, `lucide-react`) and comparison against `slateteams.com`.  
**Boundary:** Audit only — zero source, backend, or database files were modified.

---

## 1. Existing Homepage Quality (`/`, `page.tsx`, `HomePage.module.css`)
- Server Component with editorial hero, 4-module directory (`#modules`), alternating 4-module storytelling rows (`#story`), 4 trust pillars (`#trust`), platform strip (`#platform`), and CTA.
- **Gap:** The hero right-hand panel is a static 4-row `TRACKORA PLATFORM MAP` rather than a realistic, interactive Trackora workspace demonstration (sidebar, chart, recent activity table, and security status explicitly labelled `DEMO`).

## 2. Navigation Quality (`PublicHeader.tsx`, `PublicFooter.tsx`)
- `PublicHeader` provides sticky `#0B1220` bar, `Product` and `Solutions` dropdowns (`Escape` + outside-click close), top-level links (`Features`, `Security`, `Pricing`, `Contact`), `Sign In` (`/login`), `Get Started` (`/register`), and a mobile drawer.
- **Gap:** `Resources` link (from PART 07-A) is not yet present; `Product` links go to `/modules/*` while public marketing routes `/workforce-activity`, `/policy-controls`, `/analytics`, `/resources` are not yet created.

## 3. Existing Module Implementation
- Public module overviews exist at `/modules/activity` (uses standalone `activity.module.css`), `/modules/controls`, `/modules/red-alert`, `/modules/analytics` (using shared `ModuleOverview`).
- Authenticated module workspaces exist at `/dashboard/activity`, `/dashboard/policies`, `/dashboard/security`, `/dashboard/analytics` backed by `dashboard/demoData.ts`.

## 4. Missing Public Routes (vs. PART 07)
- Missing: `/workforce-activity`, `/policy-controls`, `/analytics`, `/resources`.
- Existing: `/`, `/product`, `/features`, `/security`, `/pricing`, `/about`, `/contact`, `/privacy`, `/terms`, `/login`, `/register`.

## 5. Missing Application Routes (vs. PART 08)
- Existing: `/onboarding`, `/dashboard`, `/dashboard/employees`, `/dashboard/departments`, `/dashboard/devices`, `/dashboard/activity`, `/dashboard/policies`, `/dashboard/security`, `/dashboard/analytics`, `/dashboard/reports`, `/dashboard/settings`, `/dashboard/subscription`, `/dashboard/audit-logs`, `/ui`.
- Missing: Platform Super Admin (`/admin`) and dedicated detail/modal workflows (e.g., employee detail drawer, evidence viewer modal, policy creation form).

## 6. Typography Inconsistencies
- `layout.tsx` loads `Inter`, `Space_Grotesk`, and `JetBrains_Mono`.
- `globals.css` and `ModuleOverview.module.css` use `--font-sans`, `--font-heading`, and `--font-mono`.
- **Minor gap:** Some Tailwind utility views under `/dashboard/*` rely on `font-mono` (Tailwind default) rather than explicitly binding `var(--font-jetbrains-mono)` in `@theme inline` inside `globals.css`.

## 7. Design Token Inconsistencies
- Central `:root` tokens exist in `globals.css`, but several `/dashboard/*` and `/login`/`/register` components still use hardcoded hex values (`#0B1220`, `#E4E8EE`, `#526075`) inside Tailwind arbitrary classes instead of `@theme` tokens.

## 8. Repeated Layout Patterns
- Homepage `#modules` still renders a 4-card grid in addition to the 4 alternating storytelling rows below it, creating slight visual repetition on `/`.
- `modules/activity/page.tsx` duplicates `ModuleOverview` markup using `activity.module.css`.

## 9. Responsive Problems
- Breakpoints (`360px`, `375px`, `390px`, `430px`, `768px`, `1024px`, `1280px`, `1440px`, `1600px`, `1920px`) are defined in CSS, **but have NOT been visually verified in a live browser or Playwright**.

## 10. Accessibility Issues
- `.skip-link`, `:focus-visible` (`#F58220`), `prefers-reduced-motion`, `aria-expanded`, `role="tablist"`, and WCAG 2.2 AA contrast fixes are implemented in code, **but live screen-reader/keyboard/contrast audit is NOT TESTED**.

## 11. Performance Weaknesses
- `frontend/public/` contains only default Next.js starter SVGs (`file.svg`, `globe.svg`, `next.svg`, `vercel.svg`, `window.svg`) and no optimised local photography (`next/image`) yet.
- Core Web Vitals (LCP, INP, CLS) have not yet been measured in a browser.

## 12. Product Demonstration Quality
- Homepage hero preview is a simple link list; storytelling rows show 4 key-value boxes (`INTERFACE PREVIEW`) rather than rich, realistic UI previews (timeline, allowlist rules, alert severity feed, explainable chart).

## 13. Major Visual Differences from Slate Reference (`slateteams.com`)
- Slate pairs crisp dark/light editorial sections with rich, believable **in-context product UI mockups** (real timelines, hubs, controls) directly in the hero and alternating storytelling bands, plus `Resources` in navigation.
- Trackora's structure is solid, but its homepage hero and storytelling visuals need authentic, compact Trackora UI demonstrations (`DEMO`) and curated enterprise photography to reach commercial parity without copying Slate's brand.

## 14. Best Implementation Order
1. Bind `--font-sans`, `--font-heading`, and `--font-mono` into Tailwind v4 `@theme` in `globals.css` + clean up `modules/activity` to use `ModuleOverview`.
2. Upgrade Homepage Hero (`page.tsx`) with an authentic, compact Trackora workspace demonstration (`DEMO`: sidebar, activity bar chart, recent records, RED ALERT status).
3. Upgrade Homepage Storytelling sections with distinct, module-specific interactive/visual UI previews and remove redundant repetition.
4. Add missing public routes (`/workforce-activity`, `/policy-controls`, `/analytics`, `/resources`) and `Resources` nav entry.
5. Run Playwright responsive (`360px`–`1920px`), screenshot review, and accessibility checks across all routes.

---

## Five Highest-Impact Design Improvements

1. **Authentic Hero Workspace Demonstration (`DEMO`):** Replace the static 4-row hero card with a realistic, compact Trackora application preview (mini sidebar, activity chart, recent activity table, and RED ALERT status) explicitly badged `DEMO`.
2. **Distinct Storytelling Previews per Module:** Give each of the 4 alternating homepage storytelling sections a unique UI demonstration (timeline for 01, domain rule table for 02, alert feed for 03, measured-vs-inferred card for 04) instead of identical 2x2 metric boxes.
3. **Tailwind v4 `@theme` Token Unification:** Map `--color-*` and `--font-*` tokens into Tailwind CSS v4 `@theme` in `globals.css` so utility classes use `JetBrains Mono` and brand colours consistently without hardcoded hexes.
4. **Complete Public Route Parity (`/resources`, `/workforce-activity`, `/policy-controls`, `/analytics`):** Ensure every PART 07 public route and `Resources` navigation item resolves cleanly.
5. **Visual & Responsive Browser Verification (`360px`–`1920px`):** Execute Playwright + screenshot inspection across desktop, tablet, and mobile viewports to catch any overflow, wrapping, or contrast issues.
