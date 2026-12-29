package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.billing.entity.DocumentSequence;
import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.entity.PaymentRecord;
import com.ohotech.trackora.trackora_api.billing.repository.DocumentSequenceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.FinancialNoteRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FinancialOperationsServiceTest {

    @Test
    void shouldResolveIndianFinancialYearAndAllocateSequentialNumbersWithin16Chars() {
        assertEquals("26-27", FinancialDocumentNumberService.resolveIndianFinancialYear(Instant.parse("2026-04-01T00:00:00Z")));
        assertEquals("25-26", FinancialDocumentNumberService.resolveIndianFinancialYear(Instant.parse("2026-03-31T10:00:00Z")));

        DocumentSequenceRepository seqRepo = mock(DocumentSequenceRepository.class);
        DocumentSequence seq = new DocumentSequence("INVOICE", "26-27", 0L);
        when(seqRepo.findForUpdate("INVOICE", "26-27")).thenReturn(Optional.of(seq));
        when(seqRepo.save(any())).thenAnswer(i -> i.getArgument(0));

        FinancialDocumentNumberService numService = new FinancialDocumentNumberService(seqRepo);
        String n1 = numService.allocateNextNumber("INVOICE", "INV", "26-27");
        String n2 = numService.allocateNextNumber("INVOICE", "INV", "26-27");
        assertEquals("INV/26-27/00001", n1);
        assertEquals("INV/26-27/00002", n2);
        assertTrue(n1.length() <= 16);
        assertTrue(n2.length() <= 16);
        assertThrows(IllegalStateException.class, () -> FinancialDocumentNumberService.validateDocumentNumber("TRK-INV-2026-27-00001"));
    }

    @Test
    void shouldIssueCreditNoteWithinLimitAndPreventCumulativeOverCredit() {
        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        PaymentRecordRepository paymentRepo = mock(PaymentRecordRepository.class);
        FinancialNoteRepository noteRepo = mock(FinancialNoteRepository.class);
        AuditLogService auditLogService = mock(AuditLogService.class);
        FinancialDocumentNumberService numService = new FinancialDocumentNumberService(null);

        FinancialOperationsService service = new FinancialOperationsService(
                invoiceRepo, paymentRepo, noteRepo, numService, auditLogService
        );

        UUID orgId = UUID.randomUUID();
        UUID invoiceId = UUID.randomUUID();
        Invoice invoice = new Invoice(
                "TRK-INV-2026-27-00001", orgId, UUID.randomUUID(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        );
        invoice.applyCommercialSnapshot(200000L, 36000L, 236000L, 18000L, 18000L, 0L, "CGST_SGST", "PLAN_1Y", "Annual", "Acme Pvt Ltd", null, null, "Odisha");
        invoice.applySupplierSnapshot("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", null, null, "ODISHA", "2026-27", null);

        when(invoiceRepo.findById(invoiceId)).thenReturn(Optional.of(invoice));
        when(noteRepo.save(any())).thenAnswer(i -> i.getArgument(0));
        when(noteRepo.findAllByInvoiceIdOrderByIssuedAtDesc(invoiceId)).thenReturn(List.of());

        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        FinancialNote cn = service.issueCreditNote(invoiceId, 100000L, "Partial service adjustment", null, admin);

        assertEquals("CREDIT_NOTE", cn.getNoteType());
        assertEquals(100000L, cn.getTaxablePaise());
        assertEquals(9000L, cn.getCgstPaise());
        assertEquals(9000L, cn.getSgstPaise());
        assertEquals(0L, cn.getIgstPaise());
        assertEquals(118000L, cn.getTotalPaise());
        assertEquals("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", cn.getSupplierLegalName());
        assertTrue(cn.getNoteNumber().startsWith("CN/"));
        assertTrue(cn.getNoteNumber().length() <= 16);
        assertEquals("TRK-INV-2026-27-00001", cn.getOriginalInvoiceNumber());

        when(noteRepo.findAllByInvoiceIdOrderByIssuedAtDesc(invoiceId)).thenReturn(List.of(cn));
        assertThrows(
                IllegalStateException.class,
                () -> service.issueCreditNote(invoiceId, 150000L, "Over-credit", null, admin)
        );
    }

    @Test
    void shouldSeparateInvoicedCollectedRefundedAndGstInFinancialSummary() {
        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        PaymentRecordRepository paymentRepo = mock(PaymentRecordRepository.class);
        FinancialNoteRepository noteRepo = mock(FinancialNoteRepository.class);
        FinancialOperationsService service = new FinancialOperationsService(
                invoiceRepo, paymentRepo, noteRepo, new FinancialDocumentNumberService(null), mock(AuditLogService.class)
        );

        UUID orgId = UUID.randomUUID();
        Invoice inv = new Invoice("TRK-INV-1", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));
        inv.applyCommercialSnapshot(200000L, 36000L, 236000L, 0L, 0L, 36000L, "IGST", "PLAN_1Y", "Annual", "Org", null, null, "Delhi");
        inv.applySupplierSnapshot("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", null, null, "ODISHA", "2026-27", null);

        PaymentRecord pay = new PaymentRecord(UUID.randomUUID(), orgId, new BigDecimal("2360.00"), "CASHFREE", "PARTIALLY_REFUNDED", "trk_1", null);
        pay.setAmountPaise(236000L);
        pay.markRefunded(50000L, true);

        when(invoiceRepo.findAll()).thenReturn(List.of(inv));
        when(paymentRepo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(pay));
        when(noteRepo.findAllByOrderByIssuedAtDesc()).thenReturn(List.of());

        var report = service.getFinancialSummary("2026-27");
        assertEquals(236000L, report.invoicedPaise());
        assertEquals(236000L, report.collectedPaise());
        assertEquals(50000L, report.refundedPaise());
        assertEquals(186000L, report.netCollectionsPaise());
        assertEquals(36000L, report.igstPaise());

        String csv = service.exportGstRegisterCsv("2026-27");
        assertTrue(csv.contains("TRK-INV-1"));
        assertTrue(csv.contains("2360.00"));
    }

    @Test
    void shouldExcludeFailedAndPendingFromCollectionsAndRejectNoteOnCancelledInvoice() {
        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        PaymentRecordRepository paymentRepo = mock(PaymentRecordRepository.class);
        FinancialNoteRepository noteRepo = mock(FinancialNoteRepository.class);
        FinancialOperationsService service = new FinancialOperationsService(
                invoiceRepo, paymentRepo, noteRepo, new FinancialDocumentNumberService(null), mock(AuditLogService.class)
        );

        UUID orgId = UUID.randomUUID();
        UUID cancelledInvId = UUID.randomUUID();
        Invoice cancelledInv = new Invoice("INV/26-27/00009", orgId, UUID.randomUUID(), new BigDecimal("2000.00"), new BigDecimal("18.00"), new BigDecimal("360.00"), new BigDecimal("2360.00"));
        try {
            var field = Invoice.class.getDeclaredField("status");
            field.setAccessible(true);
            field.set(cancelledInv, "CANCELLED");
        } catch (ReflectiveOperationException ignored) {
        }
        when(invoiceRepo.findById(cancelledInvId)).thenReturn(Optional.of(cancelledInv));
        TrackoraPrincipal admin = new TrackoraPrincipal(UUID.randomUUID(), null, "super@ohotech.com", "Super", UserRole.PLATFORM_SUPER_ADMIN);
        assertThrows(IllegalStateException.class, () -> service.issueCreditNote(cancelledInvId, 10000L, "Invalid", null, admin));

        PaymentRecord failed = new PaymentRecord(UUID.randomUUID(), orgId, new BigDecimal("2360.00"), "CASHFREE", "FAILED", "trk_f", null);
        failed.setAmountPaise(236000L);
        PaymentRecord pending = new PaymentRecord(UUID.randomUUID(), orgId, new BigDecimal("2360.00"), "CASHFREE", "PENDING", "trk_p", null);
        pending.setAmountPaise(236000L);

        when(invoiceRepo.findAll()).thenReturn(List.of());
        when(paymentRepo.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(failed, pending));
        when(noteRepo.findAllByOrderByIssuedAtDesc()).thenReturn(List.of());

        var summary = service.getFinancialSummary("26-27");
        assertEquals(0L, summary.collectedPaise());
        assertEquals(236000L, summary.failedPaise());
        assertEquals(236000L, summary.pendingPaise());
        assertEquals(0L, summary.netCollectionsPaise());
    }
}
