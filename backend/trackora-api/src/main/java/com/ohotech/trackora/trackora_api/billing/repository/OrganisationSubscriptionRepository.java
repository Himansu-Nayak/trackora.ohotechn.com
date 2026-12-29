package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganisationSubscriptionRepository extends JpaRepository<OrganisationSubscription, UUID> {
    List<OrganisationSubscription> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    Optional<OrganisationSubscription> findFirstByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    Optional<OrganisationSubscription> findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(UUID organisationId, List<String> statuses);
    List<OrganisationSubscription> findAllByStatusIn(List<String> statuses);
    List<OrganisationSubscription> findAllByStatusAndTrialEndsAtBefore(String status, Instant cutoff);
    List<OrganisationSubscription> findAllByStatusAndExpiresAtBefore(String status, Instant cutoff);
    List<OrganisationSubscription> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
}
