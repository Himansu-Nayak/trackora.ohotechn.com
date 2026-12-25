# TRACKORA — Enterprise Design System Specification

## 1. Brand & Module Colour Tokens

| Token | Hex | Usage |
|---|---|---|
| `--color-navy` | `#0B1220` | Primary dark header, sidebar, platform strip, high-contrast headings |
| `--color-slate` | `#111D30` | Elevated dark surfaces, secondary dark panels, card headings |
| `--color-orange` | `#F58220` | Trackora brand accent, active focus rings, primary CTA highlights |
| `--color-blue` | `#268FE0` | Signal Blue — links, informational states, Module 02 accent |
| `--color-silver` | `#E8EDF4` | Subtle borders, dividers, table rules |
| `--color-surface` | `#F5F6F8` | Page canvas background |
| `--color-white` | `#FFFFFF` | Card surfaces, topbars, elevated content panels |
| `--color-text-primary` | `#172238` | Body copy and primary UI labels |
| `--color-text-secondary` | `#526075` | Muted labels and descriptions (meets ≥ 4.5:1 on `#FFFFFF` and `#F5F6F8`) |
| `--color-border` | `#E4E8EE` | Default card and input borders |

### Module Accent Tokens

| Module | Token | Hex |
|---|---|---|
| Module 01 — Workforce Activity | `--module-activity` | `#E94F54` |
| Module 02 — Policy & Access Controls | `--module-controls` | `#268FE0` |
| Module 03 — RED ALERT Security | `--module-redalert` | `#A34BBB` |
| Module 04 — AI Workforce Analytics | `--module-analytics` | `#E99B25` |

### Semantic Status Tokens

| State | Foreground | Background | Border |
|---|---|---|---|
| Success / Active | `#0F764A` | `#ECFDF5` | `#A7F3D0` |
| Warning / Review | `#9A5B04` | `#FFFBEB` | `#FDE68A` |
| Danger / Alert | `#B42318` | `#FEF3F2` | `#FECACA` |
| Info / Neutral | `#1E40AF` | `#EFF6FF` | `#BFDBFE` |

---

## 2. Typography Scale

| Role | Font Family | Variable | Weights |
|---|---|---|---|
| Headings & Brand | `Space Grotesk` | `--font-space-grotesk` | `500`, `600`, `700` |
| Body & UI | `Inter` | `--font-inter` | `400`, `500`, `600`, `700` |
| Technical Values (IDs, timestamps, metrics) | `JetBrains Mono` | `--font-jetbrains-mono` | `400`, `500`, `600` |

| Scale Token | Size | Line Height | Usage |
|---|---|---|---|
| `--text-display` | `clamp(2.25rem, 4.5vw, 4rem)` | `1.06` | Public hero display title |
| `--text-h1` | `1.875rem` (`30px`) | `1.2` | Page titles |
| `--text-h2` | `1.375rem` (`22px`) | `1.3` | Section & card headings |
| `--text-h3` | `1.0625rem` (`17px`) | `1.4` | Sub-section / capability titles |
| `--text-body` | `0.875rem` (`14px`) | `1.65` | Standard body & table cells |
| `--text-sm` | `0.8125rem` (`13px`) | `1.5` | Secondary descriptions |
| `--text-xs` | `0.75rem` (`12px`) | `1.4` | Minimum readable label/eyebrow/footer size (avoid `< 12px`) |

---

## 3. Spacing, Layout, Borders & Elevation

- **Spacing scale:** `4px`, `8px`, `12px`, `16px`, `20px`, `24px`, `32px`, `48px`, `64px`, `80px`.
- **Container max-width:** `1280px` (public/content), `1440px` (authenticated workspace).
- **Border radius:** Sharp/restrained enterprise geometry — `2px` (`--radius-sm` for badges/buttons), `4px` (`--radius-md` for cards, inputs, modals). Avoid `rounded-full` pill cards or `16px+` rounded containers.
- **Borders:** `1px solid #E4E8EE`; module cards use `3px solid var(--module-accent)` top accent.
- **Elevation:**
  - Level 0 (canvas): `#F5F6F8`, no shadow.
  - Level 1 (card/panel): `#FFFFFF`, `1px solid #E4E8EE`, no shadow at rest.
  - Level 2 (interactive hover): `0 12px 28px rgba(11, 18, 32, 0.08)` with border accent.
  - Level 3 (modal/popover/dropdown): `0 20px 44px rgba(11, 18, 32, 0.16)`.

---

## 4. Breakpoints

| Name | Width | Layout Behaviour |
|---|---|---|
| Mobile S | `360px` | Single-column grids, stacked header actions, 16px horizontal padding |
| Mobile M | `390px` | Single-column grids, compact table scroll wrapper |
| Tablet | `768px` | 2-column capability/KPI grids, collapsible sidebar drawer |
| Laptop | `1024px` | 2-column module grid, persistent compact sidebar |
| Desktop | `1440px+` | Full workspace sidebar + 12-column grid within `1440px` max-width |

---

## 5. Component States & Motion Principles

- **Focus:** `2px solid #F58220` with `2px` offset on `:focus-visible`.
- **Disabled:** `opacity: 0.55`, `cursor: not-allowed`, non-interactive.
- **Loading:** Neutral `#E8EDF4` skeleton blocks matching target layout dimensions.
- **Motion:** Restrained `150ms–180ms ease` transitions on border-color, background-color, and subtle `translateY(-2px)` card hover. Always wrap transforms/transitions in `@media (prefers-reduced-motion: reduce) { ... }`.
