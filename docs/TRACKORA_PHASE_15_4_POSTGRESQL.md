# TRACKORA — PHASE 15.4 POSTGRESQL INTEGRATION

**Status:** `BLOCKED` (`DB_PASSWORD` is unset in the local environment)

- Flyway migrations `V1`–`V10` are present and unchanged.
- `TrackoraPostgresIntegrationTest` and `TrackoraApiApplicationTests` were skipped (`2` skipped) because `DB_PASSWORD=False`.
- Run `.\mvnw.cmd test -Dtest=TrackoraPostgresIntegrationTest -Dspring.profiles.active=pgtest` once `DB_PASSWORD` is supplied in the local shell.
