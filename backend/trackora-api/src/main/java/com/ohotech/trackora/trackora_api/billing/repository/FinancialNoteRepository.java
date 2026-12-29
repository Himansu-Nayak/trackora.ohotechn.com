package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FinancialNoteRepository extends JpaRepository<FinancialNote, UUID> {
    List<FinancialNote> findAllByOrganisationIdOrderByIssuedAtDesc(UUID organisationId);
    List<FinancialNote> findAllByInvoiceIdOrderByIssuedAtDesc(UUID invoiceId);
    List<FinancialNote> findAllByOrderByIssuedAtDesc();
}
