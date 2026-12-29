package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareProductVariantRepository extends JpaRepository<SoftwareProductVariant, UUID> {
    List<SoftwareProductVariant> findAllByProductIdOrderByCreatedAtAsc(UUID productId);
    Optional<SoftwareProductVariant> findByProductIdAndCode(UUID productId, String code);
}
