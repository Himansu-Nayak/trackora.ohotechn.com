package com.ohotech.trackora.trackora_api.notifications.repository;

import com.ohotech.trackora.trackora_api.notifications.entity.InAppNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InAppNotificationRepository extends JpaRepository<InAppNotification, UUID> {
    List<InAppNotification> findTop50ByRecipientUserIdOrderByCreatedAtDesc(UUID recipientUserId);
    long countByRecipientUserIdAndReadFalse(UUID recipientUserId);
    Optional<InAppNotification> findByIdAndRecipientUserId(UUID id, UUID recipientUserId);
}
