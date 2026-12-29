package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.FinancialNoteRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class FinancialOperationsService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRecordRepository paymentRepository;
    private final FinancialNoteRepository noteRepository;
    private final FinancialDocumentNumberService numberService;
    private final AuditLogService auditLogService;

    public FinancialOperationsService(
            InvoiceRepository invoiceRepository,
            PaymentRecordRepository paymentRepository,
            FinancialNoteRepository noteRepository,
            FinancialDocumentNumberService numberService,
            AuditLogService auditLogService
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.noteRepository = noteRepository;
        this.numberService = numberService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public FinancialNote issueCreditNote(UUID invoiceId, long taxablePaise, String reason, UUID paymentId, TrackoraPrincipal actor) {
        return issueNote("CREDIT_NOTE", "CN", invoiceId, taxablePaise, reason, paymentId, actor);
    }

    @Transactional
    public FinancialNote issueDebitNote(UUID invoiceId, long taxablePaise, String reason, UUID paymentId, TrackoraPrincipal actor) {
        return issueNote("DEBIT_NOTE", "DN", invoiceId, taxablePaise, reason, paymentId, actor);
    }

    private FinancialNote issueNote(
            String noteType,
            String prefix,
            UUID invoiceId,
            long taxablePaise,
            String reason,
            UUID paymentId,
            TrackoraPrincipal actor
    ) {
        if (taxablePaise <= 0L) {
            throw new IllegalArgumentException("Taxable adjustment amount must be positive.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Reason is required for issuing a " + noteType + ".");
        }
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found."));
        if ("CANCELLED".equalsIgnoreCase(invoice.getStatus()) || "VOID".equalsIgnoreCase(invoice.getStatus())) {
            throw new IllegalStateException("Cannot issue a financial note against a " + invoice.getStatus() + " invoice.");
        }

        if ("CREDIT_NOTE".equals(noteType)) {
            long invoiceSubtotalPaise = invoice.getSubtotalPaise() != null
                    ? invoice.getSubtotalPaise()
                    : invoice.getSubtotalInr().movePointRight(2).longValueExact();
            long existingCreditTaxable = noteRepository.findAllByInvoiceIdOrderByIssuedAtDesc(invoiceId).stream()
                    .filter(n -> "CREDIT_NOTE".equals(n.getNoteType()))
                    .mapToLong(FinancialNote::getTaxablePaise)
                    .sum();
            if (existingCreditTaxable + taxablePaise > invoiceSubtotalPaise) {
                throw new IllegalStateException(
                        "Cumulative credit notes (" + (existingCreditTaxable + taxablePaise)
                                + " paise) cannot exceed original invoice taxable value (" + invoiceSubtotalPaise + " paise)."
                );
            }
        }

        BigDecimal rate = invoice.getGstRatePct() != null ? invoice.getGstRatePct().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        long rateBasisPoints = rate.movePointRight(2).longValueExact();
        long taxPaise = Math.round((taxablePaise * rateBasisPoints) / 10000.0d);
        boolean intraState = "CGST_SGST".equalsIgnoreCase(invoice.getTaxType());
        long cgstPaise = intraState ? taxPaise / 2L : 0L;
        long sgstPaise = intraState ? taxPaise - cgstPaise : 0L;
        long igstPaise = intraState ? 0L : taxPaise;
        long totalPaise = taxablePaise + taxPaise;

        String fy = FinancialDocumentNumberService.resolveIndianFinancialYear(Instant.now());
        String noteNumber = numberService.allocateNextNumber(noteType, prefix, fy);

        FinancialNote note = new FinancialNote(
                noteNumber,
                noteType,
                fy,
                invoice.getId(),
                invoice.getOrganisationId(),
                paymentId,
                taxablePaise,
                rate,
                cgstPaise,
                sgstPaise,
                igstPaise,
                totalPaise,
                invoice.getTaxType(),
                reason.trim(),
                invoice.getSupplierLegalName(),
                invoice.getSupplierGstin(),
                invoice.getSupplierAddress(),
                invoice.getBillingOrgName(),
                invoice.getBillingGstin(),
                actor != null ? actor.userId() : null
        );
        note.applyOriginalInvoiceSnapshot(invoice.getInvoiceNumber(), invoice.getIssuedAt());
        FinancialNote saved = noteRepository.save(note);

        if (auditLogService != null) {
            auditLogService.record(
                    invoice.getOrganisationId(),
                    actor != null ? actor.userId() : null,
                    actor != null ? actor.email() : "system",
                    noteType + "_ISSUED",
                    "FINANCIAL_NOTE",
                    saved.getId() != null ? saved.getId().toString() : noteNumber,
                    "Issued " + noteNumber + " against invoice " + invoice.getInvoiceNumber() + " for " + totalPaise + " paise"
            );
        }
        return saved;
    }

    public List<FinancialNote> listAllNotes() {
        return noteRepository.findAllByOrderByIssuedAtDesc();
    }

    public List<FinancialNote> listNotesForOrganisation(UUID organisationId) {
        return noteRepository.findAllByOrganisationIdOrderByIssuedAtDesc(organisationId);
    }

    public FinancialSummaryReport getFinancialSummary(String financialYear) {
        String fyFilter = financialYear != null && !financialYear.isBlank() ? financialYear.trim() : null;
        List<Invoice> invoices = invoiceRepository.findAll().stream()
                .filter(inv -> fyFilter == null || fyFilter.equals(inv.getFinancialYear()))
                .toList();
        List<PaymentRecord> payments = paymentRepository.findAllByOrderByCreatedAtDesc();
        List<FinancialNote> notes = noteRepository.findAllByOrderByIssuedAtDesc().stream()
                .filter(n -> fyFilter == null || fyFilter.equals(n.getFinancialYear()))
                .toList();

        long invoicedPaise = invoices.stream()
                .mapToLong(i -> i.getTotalPaise() != null ? i.getTotalPaise() : i.getTotalInr().movePointRight(2).longValueExact())
                .sum();
        long taxablePaise = invoices.stream()
                .mapToLong(i -> i.getSubtotalPaise() != null ? i.getSubtotalPaise() : i.getSubtotalInr().movePointRight(2).longValueExact())
                .sum();
        long cgstPaise = invoices.stream().mapToLong(Invoice::getCgstPaise).sum();
        long sgstPaise = invoices.stream().mapToLong(Invoice::getSgstPaise).sum();
        long igstPaise = invoices.stream().mapToLong(Invoice::getIgstPaise).sum();

        long collectedPaise = payments.stream()
                .filter(p -> "VERIFIED".equals(p.getPaymentState()) || "PARTIALLY_REFUNDED".equals(p.getPaymentState()) || "REFUNDED".equals(p.getPaymentState()))
                .mapToLong(p -> p.getAmountPaise() != null ? p.getAmountPaise() : p.getAmountInr().movePointRight(2).longValueExact())
                .sum();
        long pendingPaise = payments.stream()
                .filter(p -> "CREATED".equals(p.getPaymentState()) || "PENDING".equals(p.getPaymentState()))
                .mapToLong(p -> p.getAmountPaise() != null ? p.getAmountPaise() : p.getAmountInr().movePointRight(2).longValueExact())
                .sum();
        long failedPaise = payments.stream()
                .filter(p -> "FAILED".equals(p.getPaymentState()) || "EXPIRED".equals(p.getPaymentState()) || "CANCELLED".equals(p.getPaymentState()))
                .mapToLong(p -> p.getAmountPaise() != null ? p.getAmountPaise() : p.getAmountInr().movePointRight(2).longValueExact())
                .sum();
        long refundedPaise = payments.stream().mapToLong(PaymentRecord::getRefundedPaise).sum();

        long creditNotesPaise = notes.stream().filter(n -> "CREDIT_NOTE".equals(n.getNoteType())).mapToLong(FinancialNote::getTotalPaise).sum();
        long debitNotesPaise = notes.stream().filter(n -> "DEBIT_NOTE".equals(n.getNoteType())).mapToLong(FinancialNote::getTotalPaise).sum();

        return new FinancialSummaryReport(
                fyFilter != null ? fyFilter : "ALL",
                invoicedPaise,
                taxablePaise,
                cgstPaise,
                sgstPaise,
                igstPaise,
                cgstPaise + sgstPaise + igstPaise,
                collectedPaise,
                pendingPaise,
                failedPaise,
                refundedPaise,
                collectedPaise - refundedPaise,
                creditNotesPaise,
                debitNotesPaise,
                invoices.size(),
                notes.stream().filter(n -> "CREDIT_NOTE".equals(n.getNoteType())).count(),
                notes.stream().filter(n -> "DEBIT_NOTE".equals(n.getNoteType())).count()
        );
    }

    public String exportGstRegisterCsv(String financialYear) {
        String fyFilter = financialYear != null && !financialYear.isBlank() ? financialYear.trim() : null;
        StringBuilder sb = new StringBuilder();
        sb.append("DocType,DocNumber,FinancialYear,IssuedAt,OrganisationName,CustomerGSTIN,PlaceOfSupply,TaxType,TaxableINR,CGST_INR,SGST_INR,IGST_INR,TotalINR,Status\n");

        for (Invoice inv : invoiceRepository.findAll()) {
            if (fyFilter != null && !fyFilter.equals(inv.getFinancialYear())) continue;
            long sub = inv.getSubtotalPaise() != null ? inv.getSubtotalPaise() : inv.getSubtotalInr().movePointRight(2).longValueExact();
            long tot = inv.getTotalPaise() != null ? inv.getTotalPaise() : inv.getTotalInr().movePointRight(2).longValueExact();
            sb.append(csvRow(
                    "INVOICE", inv.getInvoiceNumber(), inv.getFinancialYear(), inv.getIssuedAt(),
                    inv.getBillingOrgName(), inv.getBillingGstin(), inv.getPlaceOfSupply(), inv.getTaxType(),
                    paiseToInr(sub), paiseToInr(inv.getCgstPaise()), paiseToInr(inv.getSgstPaise()),
                    paiseToInr(inv.getIgstPaise()), paiseToInr(tot), inv.getStatus()
            ));
        }

        for (FinancialNote note : noteRepository.findAllByOrderByIssuedAtDesc()) {
            if (fyFilter != null && !fyFilter.equals(note.getFinancialYear())) continue;
            sb.append(csvRow(
                    note.getNoteType(), note.getNoteNumber(), note.getFinancialYear(), note.getIssuedAt(),
                    note.getBillingOrgName(), note.getBillingGstin(), "", note.getTaxType(),
                    paiseToInr(note.getTaxablePaise()), paiseToInr(note.getCgstPaise()), paiseToInr(note.getSgstPaise()),
                    paiseToInr(note.getIgstPaise()), paiseToInr(note.getTotalPaise()), "ISSUED"
            ));
        }
        return sb.toString();
    }

    private String paiseToInr(long paise) {
        return BigDecimal.valueOf(paise, 2).toPlainString();
    }

    private String csvRow(Object... cols) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) row.append(',');
            String val = cols[i] != null ? String.valueOf(cols[i]) : "";
            row.append('"').append(val.replace("\"", "\"\"")).append('"');
        }
        row.append('\n');
        return row.toString();
    }

    public record FinancialSummaryReport(
            String financialYear,
            long invoicedPaise,
            long taxablePaise,
            long cgstPaise,
            long sgstPaise,
            long igstPaise,
            long totalTaxPaise,
            long collectedPaise,
            long pendingPaise,
            long failedPaise,
            long refundedPaise,
            long netCollectionsPaise,
            long creditNotesPaise,
            long debitNotesPaise,
            long invoiceCount,
            long creditNoteCount,
            long debitNoteCount
    ) {
    }
}
