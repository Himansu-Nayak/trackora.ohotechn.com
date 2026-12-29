package com.ohotech.trackora.trackora_api.notifications.repository;

import com.ohotech.trackora.trackora_api.notifications.entity.EmailOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EmailOutboxRepository extends JpaRepository<EmailOutbox, UUID> {
    List<EmailOutbox> findTop100ByOrderByCreatedAtDesc();
    List<EmailOutbox> findAllByStatusOrderByCreatedAtAsc(String status);
    List<EmailOutbox> findAllByStatusInAndNextRetryAtLessThanEqualOrderByCreatedAtAsc(
            List<String> statuses,
            Instant now
    );
    boolean existsByIdempotencyKey(String idempotencyKey);
}
