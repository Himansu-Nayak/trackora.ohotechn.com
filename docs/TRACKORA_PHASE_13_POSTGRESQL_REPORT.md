# TRACKORA — Phase 13.0 PostgreSQL 17 Report

**Status:** **BLOCKED** (for live JDBC connection; `DB_PASSWORD` not set in shell environment).

- `postgresql-x64-17` service: **Running**
- TCP `localhost:5432`: **Reachable (`True`)**
- `psql.exe` & `pg_dump.exe`: **Present** at `C:\Program Files\PostgreSQL\17\bin\`
- Isolated test profile created: `src/test/resources/application-pgtest.properties` (`trackora_phase13_test`, `trackora_app`, `${DB_PASSWORD}`, `ddl-auto=validate`).
