package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareOrderRepository extends JpaRepository<SoftwareOrder, UUID> {
    Optional<SoftwareOrder> findByIdAndOrganisationId(UUID id, UUID organisationId);
    Optional<SoftwareOrder> findByGatewayOrderId(String gatewayOrderId);
    List<SoftwareOrder> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    List<SoftwareOrder> findAllByOrderByCreatedAtDesc();
    List<SoftwareOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(String status);
}
