package com.ohotech.trackora.trackora_api.audit.service;

import com.ohotech.trackora.trackora_api.audit.entity.AuditLog;
import com.ohotech.trackora.trackora_api.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(
            UUID organisationId,
            UUID actorUserId,
            String actorEmail,
            String action,
            String entityType,
            String entityId,
            String details
    ) {
        auditLogRepository.save(
                new AuditLog(organisationId, actorUserId, actorEmail, action, entityType, entityId, details)
        );
    }
}
