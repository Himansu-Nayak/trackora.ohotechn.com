# TRACKORA — Frontend Known Issues

1. **Backend API Integration Pending:** Forms (`/contact`, `/login`, `/register`) and `/dashboard/*` views (`demoData.ts`) use local typed preview/demonstration data until Spring Boot APIs and HttpOnly session endpoints are connected.
2. **Browser Visual & Responsive Verification:** Live Chrome DevTools / Playwright inspection across `360px`–`1920px` is pending until Chrome remote debugging or Playwright is run.
3. **Platform Super Admin View:** Dedicated cross-tenant Super Admin console (`/admin`) is not yet created and awaits backend multi-tenant admin APIs.
