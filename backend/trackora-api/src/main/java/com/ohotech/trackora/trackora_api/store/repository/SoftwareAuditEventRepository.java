package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareAuditEventRepository extends JpaRepository<SoftwareAuditEvent, UUID> {
    List<SoftwareAuditEvent> findAllByOrderByCreatedAtDesc();
    List<SoftwareAuditEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
