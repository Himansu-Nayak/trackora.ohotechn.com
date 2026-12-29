package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareProductRepository extends JpaRepository<SoftwareProduct, UUID> {
    Optional<SoftwareProduct> findByCode(String code);
    List<SoftwareProduct> findAllBySalesStatusOrderByCreatedAtDesc(String salesStatus);
    List<SoftwareProduct> findAllByOrderByCreatedAtDesc();
    long countBySalesStatus(String salesStatus);
}
