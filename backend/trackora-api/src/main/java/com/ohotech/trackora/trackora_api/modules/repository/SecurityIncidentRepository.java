package com.ohotech.trackora.trackora_api.modules.repository;

import com.ohotech.trackora.trackora_api.modules.entity.SecurityIncident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SecurityIncidentRepository extends JpaRepository<SecurityIncident, UUID> {
    List<SecurityIncident> findAllByOrganisationIdOrderByDetectedAtDesc(UUID organisationId);
    Optional<SecurityIncident> findByIdAndOrganisationId(UUID id, UUID organisationId);
    long countByOrganisationIdAndStatusNot(UUID organisationId, String status);
}
