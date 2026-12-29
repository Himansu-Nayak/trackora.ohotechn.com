package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.PaymentWebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentWebhookEventRepository extends JpaRepository<PaymentWebhookEvent, UUID> {
    boolean existsByEventId(String eventId);
}
