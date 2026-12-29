package com.ohotech.trackora.trackora_api.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "document_sequences")
public class DocumentSequence {

    @EmbeddedId
    private DocumentSequenceId id;

    @Column(name = "last_seq", nullable = false)
    private long lastSeq = 0L;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected DocumentSequence() {
    }

    public DocumentSequence(String docType, String financialYear, long lastSeq) {
        this.id = new DocumentSequenceId(docType, financialYear);
        this.lastSeq = lastSeq;
        this.updatedAt = Instant.now();
    }

    public long next() {
        this.lastSeq += 1L;
        this.updatedAt = Instant.now();
        return this.lastSeq;
    }

    public long getLastSeq() {
        return lastSeq;
    }

    @Embeddable
    public static class DocumentSequenceId implements Serializable {
        @Column(name = "doc_type", length = 24)
        private String docType;

        @Column(name = "financial_year", length = 16)
        private String financialYear;

        protected DocumentSequenceId() {
        }

        public DocumentSequenceId(String docType, String financialYear) {
            this.docType = docType;
            this.financialYear = financialYear;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DocumentSequenceId that)) return false;
            return Objects.equals(docType, that.docType) && Objects.equals(financialYear, that.financialYear);
        }

        @Override
        public int hashCode() {
            return Objects.hash(docType, financialYear);
        }
    }
}
