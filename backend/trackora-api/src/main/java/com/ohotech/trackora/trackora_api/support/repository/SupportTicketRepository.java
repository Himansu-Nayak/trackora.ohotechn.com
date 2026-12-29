package com.ohotech.trackora.trackora_api.support.repository;

import com.ohotech.trackora.trackora_api.support.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    List<SupportTicket> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    List<SupportTicket> findAllByOrderByCreatedAtDesc();
    Optional<SupportTicket> findByIdAndOrganisationId(UUID id, UUID organisationId);
}
