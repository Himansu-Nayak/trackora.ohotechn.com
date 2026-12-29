package com.ohotech.trackora.trackora_api.leads.repository;

import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeadRepository extends JpaRepository<Lead, UUID> {
    List<Lead> findAllByOrderByCreatedAtDesc();
    List<Lead> findAllByAssignedToUserIdOrderByCreatedAtDesc(UUID assignedToUserId);
    Optional<Lead> findFirstByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    boolean existsByEmailIgnoreCase(String email);
    long countByStatus(String status);
}
