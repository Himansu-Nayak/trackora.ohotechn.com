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
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "subscription_id", nullable = false)
    private UUID subscriptionId;

    @Column(name = "subtotal_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalInr;

    @Column(name = "gst_rate_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRatePct;

    @Column(name = "gst_amount_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal gstAmountInr;

    @Column(name = "total_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalInr;

    @Column(name = "subtotal_paise")
    private Long subtotalPaise;

    @Column(name = "gst_paise")
    private Long gstPaise;

    @Column(name = "total_paise")
    private Long totalPaise;

    @Column(name = "cgst_paise", nullable = false)
    private long cgstPaise = 0L;

    @Column(name = "sgst_paise", nullable = false)
    private long sgstPaise = 0L;

    @Column(name = "igst_paise", nullable = false)
    private long igstPaise = 0L;

    @Column(name = "plan_code_snapshot", length = 40)
    private String planCodeSnapshot;

    @Column(name = "plan_name_snapshot", length = 120)
    private String planNameSnapshot;

    @Column(name = "billing_org_name", length = 200)
    private String billingOrgName;

    @Column(name = "billing_gstin", length = 32)
    private String billingGstin;

    @Column(name = "billing_address")
    private String billingAddress;

    @Column(name = "place_of_supply", length = 80)
    private String placeOfSupply;

    @Column(name = "tax_type", nullable = false, length = 16)
    private String taxType = "IGST";

    @Column(name = "currency", nullable = false, length = 10)
    private String currency = "INR";

    @Column(name = "supplier_legal_name", length = 200)
    private String supplierLegalName;

    @Column(name = "supplier_gstin", length = 32)
    private String supplierGstin;

    @Column(name = "supplier_address")
    private String supplierAddress;

    @Column(name = "supplier_state", length = 80)
    private String supplierState;

    @Column(name = "financial_year", length = 16)
    private String financialYear;

    @Column(name = "sac_code", length = 16)
    private String sacCode;

    @Column(name = "document_nature", nullable = false, length = 32)
    private String documentNature = "PROVISIONAL_COMMERCIAL";

    @Column(name = "status", nullable = false, length = 24)
    private String status = "ISSUED";

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    protected Invoice() {
    }

    public Invoice(
            String invoiceNumber,
            UUID organisationId,
            UUID subscriptionId,
            BigDecimal subtotalInr,
            BigDecimal gstRatePct,
            BigDecimal gstAmountInr,
            BigDecimal totalInr
    ) {
        this.invoiceNumber = invoiceNumber;
        this.organisationId = organisationId;
        this.subscriptionId = subscriptionId;
        this.subtotalInr = subtotalInr;
        this.gstRatePct = gstRatePct;
        this.gstAmountInr = gstAmountInr;
        this.totalInr = totalInr;
        this.status = "ISSUED";
        this.issuedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getSubscriptionId() {
        return subscriptionId;
    }

    public BigDecimal getSubtotalInr() {
        return subtotalInr;
    }

    public BigDecimal getGstRatePct() {
        return gstRatePct;
    }

    public BigDecimal getGstAmountInr() {
        return gstAmountInr;
    }

    public BigDecimal getTotalInr() {
        return totalInr;
    }

    public String getStatus() {
        return status;
    }

    public void markPaid() {
        this.status = "PAID";
        this.paidAt = Instant.now();
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Long getSubtotalPaise() {
        return subtotalPaise;
    }

    public Long getGstPaise() {
        return gstPaise;
    }

    public Long getTotalPaise() {
        return totalPaise;
    }

    public long getCgstPaise() {
        return cgstPaise;
    }

    public long getSgstPaise() {
        return sgstPaise;
    }

    public long getIgstPaise() {
        return igstPaise;
    }

    public String getPlanCodeSnapshot() {
        return planCodeSnapshot;
    }

    public String getPlanNameSnapshot() {
        return planNameSnapshot;
    }

    public String getBillingOrgName() {
        return billingOrgName;
    }

    public String getBillingGstin() {
        return billingGstin;
    }

    public String getBillingAddress() {
        return billingAddress;
    }

    public String getPlaceOfSupply() {
        return placeOfSupply;
    }

    public String getTaxType() {
        return taxType;
    }

    public String getCurrency() {
        return currency;
    }

    public String getSupplierLegalName() {
        return supplierLegalName;
    }

    public String getSupplierGstin() {
        return supplierGstin;
    }

    public String getSupplierAddress() {
        return supplierAddress;
    }

    public String getSupplierState() {
        return supplierState;
    }

    public String getFinancialYear() {
        return financialYear;
    }

    public String getSacCode() {
        return sacCode;
    }

    public String getDocumentNature() {
        return documentNature;
    }

    public void applySupplierSnapshot(
            String supplierLegalName,
            String supplierGstin,
            String supplierAddress,
            String supplierState,
            String financialYear,
            String sacCode
    ) {
        applySupplierSnapshot(supplierLegalName, supplierGstin, supplierAddress, supplierState, financialYear, sacCode, "PROVISIONAL_COMMERCIAL");
    }

    public void applySupplierSnapshot(
            String supplierLegalName,
            String supplierGstin,
            String supplierAddress,
            String supplierState,
            String financialYear,
            String sacCode,
            String documentNature
    ) {
        this.supplierLegalName = supplierLegalName;
        this.supplierGstin = supplierGstin;
        this.supplierAddress = supplierAddress;
        this.supplierState = supplierState;
        this.financialYear = financialYear;
        this.sacCode = sacCode;
        this.documentNature = (documentNature != null && !documentNature.isBlank())
                ? documentNature.trim()
                : "PROVISIONAL_COMMERCIAL";
    }

    public void applyCommercialSnapshot(
            long subtotalPaise,
            long gstPaise,
            long totalPaise,
            long cgstPaise,
            long sgstPaise,
            long igstPaise,
            String taxType,
            String planCodeSnapshot,
            String planNameSnapshot,
            String billingOrgName,
            String billingGstin,
            String billingAddress,
            String placeOfSupply
    ) {
        this.subtotalPaise = subtotalPaise;
        this.gstPaise = gstPaise;
        this.totalPaise = totalPaise;
        this.cgstPaise = cgstPaise;
        this.sgstPaise = sgstPaise;
        this.igstPaise = igstPaise;
        this.taxType = taxType != null ? taxType : "IGST";
        this.planCodeSnapshot = planCodeSnapshot;
        this.planNameSnapshot = planNameSnapshot;
        this.billingOrgName = billingOrgName;
        this.billingGstin = billingGstin;
        this.billingAddress = billingAddress;
        this.placeOfSupply = placeOfSupply;
        this.currency = "INR";
    }
}
