package com.ohotech.trackora.trackora_api.billing.repository;

import com.ohotech.trackora.trackora_api.billing.entity.DocumentSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DocumentSequenceRepository extends JpaRepository<DocumentSequence, DocumentSequence.DocumentSequenceId> {

    @Modifying
    @Query(
            value = "INSERT INTO document_sequences (doc_type, financial_year, last_seq, updated_at) "
                    + "VALUES (:docType, :fy, 0, NOW()) ON CONFLICT (doc_type, financial_year) DO NOTHING",
            nativeQuery = true
    )
    void ensureSequenceRowExists(@Param("docType") String docType, @Param("fy") String financialYear);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DocumentSequence d WHERE d.id.docType = :docType AND d.id.financialYear = :fy")
    Optional<DocumentSequence> findForUpdate(@Param("docType") String docType, @Param("fy") String financialYear);
}
