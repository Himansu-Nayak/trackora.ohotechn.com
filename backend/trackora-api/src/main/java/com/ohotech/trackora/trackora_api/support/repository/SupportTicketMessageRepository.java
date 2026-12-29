package com.ohotech.trackora.trackora_api.support.repository;

import com.ohotech.trackora.trackora_api.support.entity.SupportTicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SupportTicketMessageRepository extends JpaRepository<SupportTicketMessage, UUID> {
    List<SupportTicketMessage> findAllByTicketIdOrderByCreatedAtAsc(UUID ticketId);
}
