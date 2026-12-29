package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareDistributionAuthorization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareDistributionAuthorizationRepository extends JpaRepository<SoftwareDistributionAuthorization, UUID> {
    List<SoftwareDistributionAuthorization> findAllByOrderByCreatedAtDesc();
}
