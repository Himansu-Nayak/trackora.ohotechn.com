package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FinancialPdfServiceTest {

    private final FinancialPdfService pdfService = new FinancialPdfService();

    @Test
    void shouldRenderA4ProvisionalCommercialAndTaxInvoicePdf() {
        Invoice inv = new Invoice(
                "INV/26-27/00001", UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        );
        inv.applyCommercialSnapshot(200000L, 36000L, 236000L, 18000L, 18000L, 0L, "CGST_SGST", "PLAN_1Y", "Annual", "Acme Pvt Ltd", null, "Bhubaneswar", "Odisha");
        inv.applySupplierSnapshot("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", null, "Odisha", "ODISHA", "26-27", null);

        byte[] provisionalPdf = pdfService.renderInvoicePdf(inv);
        String text = new String(provisionalPdf, StandardCharsets.ISO_8859_1);
        assertTrue(text.startsWith("%PDF-1.4"));
        assertTrue(text.contains("/MediaBox [0 0 595 842]"));
        assertTrue(text.contains("PROVISIONAL COMMERCIAL INVOICE"));
        assertTrue(text.contains("INV/26-27/00001"));
        assertTrue(text.trim().endsWith("%%EOF"));

        inv.applySupplierSnapshot("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Odisha", "ODISHA", "26-27", "998314", "TAX_INVOICE");
        String taxText = new String(pdfService.renderInvoicePdf(inv), StandardCharsets.ISO_8859_1);
        assertTrue(taxText.contains("TAX INVOICE"));
        assertTrue(taxText.contains("21AAAAA0000A1Z5"));
        assertTrue(taxText.contains("998314"));
    }

    @Test
    void shouldWrapLongCustomerAddressesWithoutHorizontalClipping() {
        Invoice inv = new Invoice(
                "INV/26-27/00002", UUID.randomUUID(), UUID.randomUUID(),
                new BigDecimal("2000.00"), new BigDecimal("18.00"),
                new BigDecimal("360.00"), new BigDecimal("2360.00")
        );
        String longAddress = "Floor 14, Tower B, Cyber Security Park, Infocity Patia, Bhubaneswar, Khordha, Odisha 751024, India - Enterprise Billing Desk";
        inv.applyCommercialSnapshot(200000L, 36000L, 236000L, 18000L, 18000L, 0L, "CGST_SGST", "PLAN_1Y", "Annual", "Very Long Enterprise Customer Name Private Limited", null, longAddress, "Odisha");
        inv.applySupplierSnapshot("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", null, "Bhubaneswar", "ODISHA", "26-27", null, "PROVISIONAL_COMMERCIAL");

        String text = new String(pdfService.renderInvoicePdf(inv), StandardCharsets.ISO_8859_1);
        assertTrue(text.contains("/Count 1"));
        assertTrue(text.contains("Cyber Security Park"));
        assertTrue(text.contains("Desk"));
        assertTrue(text.trim().endsWith("%%EOF"));
    }

    @Test
    void shouldRenderCreditNotePdfWithOriginalInvoiceSnapshot() {
        FinancialNote note = new FinancialNote(
                "CN/26-27/00001", "CREDIT_NOTE", "26-27",
                UUID.randomUUID(), UUID.randomUUID(), null,
                50000L, new BigDecimal("18.00"), 4500L, 4500L, 0L, 59000L,
                "CGST_SGST", "Service credit", "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED",
                null, "Odisha", "Acme Pvt Ltd", null, UUID.randomUUID()
        );
        note.applyOriginalInvoiceSnapshot("INV/26-27/00001", Instant.parse("2026-04-10T10:00:00Z"));

        String text = new String(pdfService.renderFinancialNotePdf(note), StandardCharsets.ISO_8859_1);
        assertTrue(text.startsWith("%PDF-1.4"));
        assertTrue(text.contains("CREDIT NOTE"));
        assertTrue(text.contains("CN/26-27/00001"));
        assertTrue(text.contains("INV/26-27/00001"));
        assertTrue(text.trim().endsWith("%%EOF"));
        assertValidXrefAndOffsets(text);
    }

    @Test
    void shouldPaginateLongDocumentAcrossMultipleA4PagesWithValidXref() {
        String longReason = ("Detailed audit adjustment reason spanning multiple lines for compliance verification. ").repeat(25);
        FinancialNote note = new FinancialNote(
                "DN/26-27/00001", "DEBIT_NOTE", "26-27",
                UUID.randomUUID(), UUID.randomUUID(), null,
                100000L, new BigDecimal("18.00"), 0L, 0L, 18000L, 118000L,
                "IGST", longReason, "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED",
                null, "Odisha", "Acme Pvt Ltd", null, UUID.randomUUID()
        );
        note.applyOriginalInvoiceSnapshot("INV/26-27/00001", Instant.parse("2026-04-10T10:00:00Z"));

        String text = new String(pdfService.renderFinancialNotePdf(note), StandardCharsets.ISO_8859_1);
        assertTrue(text.startsWith("%PDF-1.4"));
        assertTrue(text.contains("/Count 2"));
        assertTrue(text.contains("DEBIT NOTE"));
        assertTrue(text.contains("DN/26-27/00001"));
        assertTrue(text.trim().endsWith("%%EOF"));
        assertValidXrefAndOffsets(text);
    }

    private void assertValidXrefAndOffsets(String pdfText) {
        int startXrefMarker = pdfText.lastIndexOf("startxref\n");
        assertTrue(startXrefMarker > 0);
        int eofMarker = pdfText.indexOf("\n%%EOF", startXrefMarker);
        int declaredXrefPos = Integer.parseInt(pdfText.substring(startXrefMarker + "startxref\n".length(), eofMarker).trim());
        assertTrue(pdfText.startsWith("xref\n", declaredXrefPos));

        String firstEntry = pdfText.substring(pdfText.indexOf("0000000000 65535 f \n") + 20, pdfText.indexOf("0000000000 65535 f \n") + 30);
        int obj1Offset = Integer.parseInt(firstEntry);
        assertTrue(pdfText.startsWith("1 0 obj", obj1Offset));
    }
}
