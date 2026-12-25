# TRACKORA — Frontend Design System (Implemented Tokens)

Central CSS custom properties are implemented in `frontend/src/app/globals.css` and fonts are loaded in `frontend/src/app/layout.tsx`:

- **Fonts:**
  - `--font-heading`: `Space Grotesk` (`--font-space-grotesk`)
  - `--font-sans`: `Inter` (`--font-inter`)
  - `--font-mono`: `JetBrains Mono` (`--font-jetbrains-mono`, utility `.font-mono-tech`)
- **Brand & Surface Colours:**
  - `--color-navy: #0b1220`
  - `--color-slate: #111d30`
  - `--color-orange: #f58220`
  - `--color-blue: #268fe0`
  - `--color-silver: #e8edf4`
  - `--color-surface: #f5f6f8`
  - `--color-white: #ffffff`
  - `--color-text-primary: #172238`
  - `--color-text-secondary: #526075`
  - `--color-text-on-dark-muted: #cbd5e1`
  - `--color-border: #e4e8ee`
- **Module Accents:**
  - `--module-activity: #e94f54`
  - `--module-controls: #268fe0`
  - `--module-redalert: #a34bbb`
  - `--module-analytics: #e99b25`
- **Accessibility & Motion:**
  - `.skip-link` for keyboard skip navigation
  - `--focus-ring: 2px solid #f58220` on `:focus-visible`
  - `@media (prefers-reduced-motion: reduce)` disabling transitions and hover transforms
