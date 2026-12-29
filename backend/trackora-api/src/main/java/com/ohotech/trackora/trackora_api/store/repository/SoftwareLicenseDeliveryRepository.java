package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseDelivery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareLicenseDeliveryRepository extends JpaRepository<SoftwareLicenseDelivery, UUID> {
    Optional<SoftwareLicenseDelivery> findByOrderId(UUID orderId);
    List<SoftwareLicenseDelivery> findAllByOrderByCreatedAtDesc();
    List<SoftwareLicenseDelivery> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(String status);
}
