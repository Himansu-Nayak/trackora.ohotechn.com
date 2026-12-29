package com.ohotech.trackora.trackora_api.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "financial_notes")
public class FinancialNote {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "note_number", nullable = false, unique = true, length = 48)
    private String noteNumber;

    @Column(name = "note_type", nullable = false, length = 16)
    private String noteType;

    @Column(name = "financial_year", nullable = false, length = 16)
    private String financialYear;

    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(name = "taxable_paise", nullable = false)
    private long taxablePaise;

    @Column(name = "gst_rate_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRatePct;

    @Column(name = "cgst_paise", nullable = false)
    private long cgstPaise;

    @Column(name = "sgst_paise", nullable = false)
    private long sgstPaise;

    @Column(name = "igst_paise", nullable = false)
    private long igstPaise;

    @Column(name = "total_paise", nullable = false)
    private long totalPaise;

    @Column(name = "tax_type", nullable = false, length = 16)
    private String taxType;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "supplier_legal_name", length = 200)
    private String supplierLegalName;

    @Column(name = "supplier_gstin", length = 32)
    private String supplierGstin;

    @Column(name = "supplier_address")
    private String supplierAddress;

    @Column(name = "billing_org_name", length = 200)
    private String billingOrgName;

    @Column(name = "billing_gstin", length = 32)
    private String billingGstin;

    @Column(name = "issued_by")
    private UUID issuedBy;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(name = "original_invoice_number", length = 48)
    private String originalInvoiceNumber;

    @Column(name = "original_invoice_issued_at")
    private Instant originalInvoiceIssuedAt;

    protected FinancialNote() {
    }

    public FinancialNote(
            String noteNumber,
            String noteType,
            String financialYear,
            UUID invoiceId,
            UUID organisationId,
            UUID paymentId,
            long taxablePaise,
            BigDecimal gstRatePct,
            long cgstPaise,
            long sgstPaise,
            long igstPaise,
            long totalPaise,
            String taxType,
            String reason,
            String supplierLegalName,
            String supplierGstin,
            String supplierAddress,
            String billingOrgName,
            String billingGstin,
            UUID issuedBy
    ) {
        this.noteNumber = noteNumber;
        this.noteType = noteType;
        this.financialYear = financialYear;
        this.invoiceId = invoiceId;
        this.organisationId = organisationId;
        this.paymentId = paymentId;
        this.taxablePaise = taxablePaise;
        this.gstRatePct = gstRatePct;
        this.cgstPaise = cgstPaise;
        this.sgstPaise = sgstPaise;
        this.igstPaise = igstPaise;
        this.totalPaise = totalPaise;
        this.taxType = taxType;
        this.reason = reason;
        this.supplierLegalName = supplierLegalName;
        this.supplierGstin = supplierGstin;
        this.supplierAddress = supplierAddress;
        this.billingOrgName = billingOrgName;
        this.billingGstin = billingGstin;
        this.issuedBy = issuedBy;
        this.issuedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getNoteNumber() { return noteNumber; }
    public String getNoteType() { return noteType; }
    public String getFinancialYear() { return financialYear; }
    public UUID getInvoiceId() { return invoiceId; }
    public UUID getOrganisationId() { return organisationId; }
    public UUID getPaymentId() { return paymentId; }
    public long getTaxablePaise() { return taxablePaise; }
    public BigDecimal getGstRatePct() { return gstRatePct; }
    public long getCgstPaise() { return cgstPaise; }
    public long getSgstPaise() { return sgstPaise; }
    public long getIgstPaise() { return igstPaise; }
    public long getTotalPaise() { return totalPaise; }
    public String getTaxType() { return taxType; }
    public String getCurrency() { return currency; }
    public String getReason() { return reason; }
    public String getSupplierLegalName() { return supplierLegalName; }
    public String getSupplierGstin() { return supplierGstin; }
    public String getSupplierAddress() { return supplierAddress; }
    public String getBillingOrgName() { return billingOrgName; }
    public String getBillingGstin() { return billingGstin; }
    public UUID getIssuedBy() { return issuedBy; }
    public Instant getIssuedAt() { return issuedAt; }
    public String getOriginalInvoiceNumber() { return originalInvoiceNumber; }
    public Instant getOriginalInvoiceIssuedAt() { return originalInvoiceIssuedAt; }

    public void applyOriginalInvoiceSnapshot(String invoiceNumber, Instant invoiceIssuedAt) {
        this.originalInvoiceNumber = invoiceNumber;
        this.originalInvoiceIssuedAt = invoiceIssuedAt;
    }
}
