# TRACKORA — PHASE 17 DATABASE VERIFICATION

**Status:** `PARTIAL` (PostgreSQL 17.8 & Flyway `V1–V11` `PASS` via `postgres` on isolated `trackora_phase13_test`; `trackora_app` role auth `BLOCKED`)

- `TrackoraApiApplicationTests`: `1/1` passed (`ddl-auto=validate`, `34` JPA repositories).
- `TrackoraPostgresIntegrationTest`: `4/4` passed (`Organisation`, `User`, `V10` billing, `EmailOtpToken` FK + atomic consumption, `23505` webhook uniqueness, `TransactionTemplate` rollback).
- `trackora_app` password authentication remains `BLOCKED` (`TASK 16-A`).
