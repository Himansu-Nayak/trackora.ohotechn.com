package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareSubscriptionRepository extends JpaRepository<SoftwareSubscription, UUID> {
    Optional<SoftwareSubscription> findByIdAndOrganisationId(UUID id, UUID organisationId);
    List<SoftwareSubscription> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    List<SoftwareSubscription> findAllByOrderId(UUID orderId);
    List<SoftwareSubscription> findAllByOrderByCreatedAtDesc();
}
