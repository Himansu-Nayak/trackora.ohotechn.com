package com.ohotech.trackora.trackora_api.organisation.repository;

import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganisationRepository extends JpaRepository<Organisation, UUID> {

    Optional<Organisation> findBySlug(String slug);

    boolean existsBySlug(String slug);

    long countByStatus(OrganisationStatus status);
}
