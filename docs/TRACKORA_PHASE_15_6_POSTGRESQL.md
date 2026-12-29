# TRACKORA — PHASE 15.6 POSTGRESQL INTEGRATION

**Status:** `BLOCKED` (`DB_PASSWORD` is unset in the local environment)

- `postgresql-x64-17` Windows service is `Running`.
- Flyway `V1–V10` (`V10__phase15_commercial_saas.sql`) are in place.
- `TrackoraPostgresIntegrationTest` and `TrackoraApiApplicationTests` were skipped (`2` skipped) because `DB_PASSWORD=False`.
- Owner action: set `$env:DB_PASSWORD` and run `.\mvnw.cmd test -Dtest=TrackoraPostgresIntegrationTest -Dspring.profiles.active=pgtest` against `trackora_phase13_test`.
