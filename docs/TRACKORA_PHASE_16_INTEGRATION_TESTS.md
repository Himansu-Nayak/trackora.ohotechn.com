# TRACKORA — PHASE 16 INTEGRATION TESTS

**Status:** `PASS` (`95` run, `0` failures, `0` errors, `0` skipped)

- `TrackoraApiApplicationTests`: `1` run, `0` failures, `0` errors, `0` skipped (Spring Boot context + Flyway + Hibernate `validate` on `pgtest` profile).
- `TrackoraPostgresIntegrationTest`: `3` run, `0` failures, `0` errors, `0` skipped:
  1. `shouldStartContextValidateV1ToV11AndPersistTenantAndBillingEntities`
  2. `shouldEnforceWebhookEventIdUniqueness` (verified SQLState `23505` on `payment_webhook_events_event_id_key`)
  3. `shouldRollbackTransactionOnException` (verified `TransactionTemplate` rollback on `Organisation`)
