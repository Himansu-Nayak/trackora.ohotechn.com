# TRACKORA — PHASE 18 ORGANISATION STATE MACHINE

**Status:** `PASS`

## Enforced Transitions (`OrganisationStateTransitionValidator`)

- `PENDING_VERIFICATION` -> `PENDING_APPROVAL`, `REJECTED` (cannot skip email verification directly to `ACTIVE`)
- `PENDING_APPROVAL` -> `ACTIVE`, `REJECTED`, `SUSPENDED`
- `ACTIVE` -> `SUSPENDED`, `ARCHIVED` (duplicate `ACTIVE -> ACTIVE` rejected)
- `SUSPENDED` -> `ACTIVE`, `ARCHIVED`
- `REJECTED` -> `PENDING_APPROVAL`, `ARCHIVED`
- `ARCHIVED` -> (terminal)
