package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    List<Invoice> findAllByOrganisationIdOrderByIssuedAtDesc(UUID organisationId);
    Optional<Invoice> findByIdAndOrganisationId(UUID id, UUID organisationId);

    @Query("select coalesce(sum(i.totalInr), 0) from Invoice i where i.status = 'PAID'")
    BigDecimal sumPaidTotalInr();
}
