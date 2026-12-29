package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, UUID> {
    List<PaymentRecord> findAllByOrganisationIdOrderByCreatedAtDesc(UUID organisationId);
    List<PaymentRecord> findAllByOrderByCreatedAtDesc();
    Optional<PaymentRecord> findByIdempotencyKey(String idempotencyKey);
    Optional<PaymentRecord> findByGatewayOrderId(String gatewayOrderId);
}
