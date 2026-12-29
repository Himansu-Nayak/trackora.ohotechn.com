package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.BillingNotificationSent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BillingNotificationSentRepository extends JpaRepository<BillingNotificationSent, UUID> {
    boolean existsByNotificationKey(String notificationKey);
}
