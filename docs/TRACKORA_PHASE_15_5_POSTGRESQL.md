# TRACKORA — PHASE 15.5 POSTGRESQL INTEGRATION

**Status:** `BLOCKED` (`DB_PASSWORD` is unset in the local environment)

- Local `postgresql-x64-17` service is `Running`.
- `TrackoraPostgresIntegrationTest` and `TrackoraApiApplicationTests` were skipped (`2` skipped) because `DB_PASSWORD=False`.
- Live execution of Flyway `V1–V10` against `trackora_phase13_test` requires the owner to set `$env:DB_PASSWORD` and run `.\mvnw.cmd test -Dtest=TrackoraPostgresIntegrationTest -Dspring.profiles.active=pgtest`.
