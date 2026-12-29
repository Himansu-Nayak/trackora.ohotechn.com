# TRACKORA — Phase 9.0 Baseline Discovery

**Date:** 2026-12-28  
**Branch:** `feature/saas-foundation` (`90` working tree entries)  
**Migrations:** `V1` through `V7`  
**Backend Baseline:** `62` tests (`61` passed, `1` skipped `TrackoraApiApplicationTests`)  
**Frontend Baseline:** `39` static routes (`tsc` `0`, `eslint` `0`), `3/3` Playwright UI tests passing.

## Phase 9 Gaps Identified
1. **CRM Kanban & Lead Intelligence:** Missing bulk lead actions, explainable rule-based lead scoring, lead merging, source/ageing/funnel intelligence.
2. **Campaign Management:** Missing `campaigns` table, budget/cost-per-lead calculation, and campaign attribution on `leads`.
3. **Staff Productivity & Task Automation:** Missing `staff_tasks` table, scheduled overdue task/follow-up escalation job, and staff performance/workload metrics.
4. **Customer Self-Service & Support Satisfaction:** Missing `/dashboard/crm` Kanban UI and support ticket satisfaction rating (`1`–`5`).
5. **External Blockers:** Live PostgreSQL (`DB_PASSWORD`) and SMTP (`MAIL_HOST`) remain unavailable in the local shell environment.
