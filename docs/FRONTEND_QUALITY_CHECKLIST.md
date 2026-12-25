# TRACKORA — Visual & Engineering Quality Acceptance Gate

- **Design:** Visual hierarchy, restrained whitespace, `#0B1220`/`#F58220`/`#268FE0` + module accents, `Space Grotesk` / `Inter` / `JetBrains Mono`, no AI-template clutter or fake logos/metrics.
- **Functionality:** Every button, dropdown, tab, search, filter, pagination, form, modal, and drawer works; `DEMO` data clearly labelled.
- **Responsiveness:** Verified with screenshots at `360px`, `375px`, `390px`, `430px`, `768px`, `1024px`, `1280px`, `1440px`, `1600px`, `1920px` (zero horizontal overflow or clipped text).
- **Accessibility (WCAG 2.2 AA):** Semantic landmarks, `SkipLink`, `:focus-visible` ring, `>= 4.5:1` contrast, `prefers-reduced-motion`, status not communicated by colour alone.
- **Engineering:** `npx tsc --noEmit`, `npm run lint`, `npm run build` pass with `0` errors; zero console or hydration errors; `backend/` and `database/` untouched.
