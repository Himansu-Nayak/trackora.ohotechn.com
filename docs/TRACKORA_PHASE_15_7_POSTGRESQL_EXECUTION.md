# TRACKORA — PHASE 15.7 POSTGRESQL EXECUTION

**Status:** `BLOCKED` (`DB_PASSWORD` is not exported in `Process`, `User`, or `Machine` environment variables)

- Target test config (`application-pgtest.properties`): `jdbc:postgresql://localhost:5432/trackora_phase13_test`, user `trackora_app`, `ddl-auto=validate`.
- `TrackoraPostgresIntegrationTest` was updated to test `V10` billing & webhook persistence alongside `Organisation`/`User`, but both `TrackoraPostgresIntegrationTest` and `TrackoraApiApplicationTests` were skipped (`2` skipped) because `DB_PASSWORD` is unset.
- Owner command to run once `DB_PASSWORD` is set in PowerShell:
  `.\mvnw.cmd test -Dtest=TrackoraPostgresIntegrationTest -Dspring.profiles.active=pgtest`
