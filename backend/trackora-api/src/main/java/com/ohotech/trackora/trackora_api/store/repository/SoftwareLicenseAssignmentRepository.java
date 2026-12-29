package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareLicenseAssignmentRepository extends JpaRepository<SoftwareLicenseAssignment, UUID> {
    Optional<SoftwareLicenseAssignment> findByIdAndOrganisationId(UUID id, UUID organisationId);
    Optional<SoftwareLicenseAssignment> findByOrderItemId(UUID orderItemId);
    List<SoftwareLicenseAssignment> findAllByOrganisationIdOrderByAssignedAtDesc(UUID organisationId);
    List<SoftwareLicenseAssignment> findAllByOrderId(UUID orderId);
    boolean existsByOrganisationIdAndProductIdAndRevokedAtIsNull(UUID organisationId, UUID productId);
}
