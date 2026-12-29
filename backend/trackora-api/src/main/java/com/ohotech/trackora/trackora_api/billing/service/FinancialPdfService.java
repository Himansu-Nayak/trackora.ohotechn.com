package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates standards-compliant A4 (595 x 842 pt) PDF 1.4 documents directly from
 * authoritative persisted {@link Invoice} and {@link FinancialNote} snapshots.
 *
 * <p>Wraps long text fields cleanly to prevent horizontal clipping and paginates
 * automatically across multiple A4 pages when content exceeds one page.
 */
@Service
public class FinancialPdfService {

    private static final int MAX_LINE_CHARS = 78;
    private static final int LINES_PER_PAGE = 45;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm 'IST'")
            .withZone(ZoneId.of("Asia/Kolkata"));

    public byte[] renderInvoicePdf(Invoice invoice) {
        String title = "TAX_INVOICE".equalsIgnoreCase(invoice.getDocumentNature())
                ? "TAX INVOICE (ORIGINAL FOR RECIPIENT)"
                : "PROVISIONAL COMMERCIAL INVOICE (GSTIN/SAC PENDING)";

        List<String> lines = new ArrayList<>();
        lines.add("TRACKORA - " + title);
        lines.add("------------------------------------------------------------------------------");
        addWrappedField(lines, "Document Number : ", safe(invoice.getInvoiceNumber()));
        addWrappedField(lines, "Document Nature : ", safe(invoice.getDocumentNature()));
        addWrappedField(lines, "Financial Year  : ", safe(invoice.getFinancialYear()));
        addWrappedField(lines, "Issue Date      : ", invoice.getIssuedAt() != null ? DATE_FMT.format(invoice.getIssuedAt()) : "-");
        addWrappedField(lines, "Status          : ", safe(invoice.getStatus()));
        lines.add("");
        lines.add("SUPPLIER DETAILS");
        addWrappedField(lines, "Legal Name      : ", safe(invoice.getSupplierLegalName(), "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED"));
        addWrappedField(lines, "Supplier GSTIN  : ", safe(invoice.getSupplierGstin(), "PENDING OWNER/CA CONFIRMATION"));
        addWrappedField(lines, "Supplier State  : ", safe(invoice.getSupplierState(), "-"));
        addWrappedField(lines, "Address         : ", safe(invoice.getSupplierAddress(), "-"));
        addWrappedField(lines, "SAC Code        : ", safe(invoice.getSacCode(), "PENDING CA CLASSIFICATION"));
        lines.add("");
        lines.add("RECIPIENT DETAILS");
        addWrappedField(lines, "Organisation    : ", safe(invoice.getBillingOrgName(), "-"));
        addWrappedField(lines, "Customer GSTIN  : ", safe(invoice.getBillingGstin(), "Unregistered / Not Provided"));
        addWrappedField(lines, "Place of Supply : ", safe(invoice.getPlaceOfSupply(), "-"));
        addWrappedField(lines, "Address         : ", safe(invoice.getBillingAddress(), "-"));
        lines.add("");
        lines.add("SUPPLY & TAX BREAKDOWN (" + safe(invoice.getCurrency(), "INR") + ")");
        addWrappedField(lines, "Plan            : ", safe(invoice.getPlanNameSnapshot(), invoice.getPlanCodeSnapshot()));
        long subPaise = invoice.getSubtotalPaise() != null
                ? invoice.getSubtotalPaise()
                : invoice.getSubtotalInr().movePointRight(2).longValueExact();
        long totPaise = invoice.getTotalPaise() != null
                ? invoice.getTotalPaise()
                : invoice.getTotalInr().movePointRight(2).longValueExact();
        addWrappedField(lines, "Taxable Value   : ", "INR " + formatInr(subPaise));
        addWrappedField(lines, "Tax Type / Rate : ", safe(invoice.getTaxType()) + " @ " + invoice.getGstRatePct() + "%");
        addWrappedField(lines, "CGST            : ", "INR " + formatInr(invoice.getCgstPaise()));
        addWrappedField(lines, "SGST            : ", "INR " + formatInr(invoice.getSgstPaise()));
        addWrappedField(lines, "IGST            : ", "INR " + formatInr(invoice.getIgstPaise()));
        addWrappedField(lines, "TOTAL AMOUNT    : ", "INR " + formatInr(totPaise));
        lines.add("");
        lines.add("------------------------------------------------------------------------------");
        lines.add("System-generated from persisted Trackora snapshot. No fake IRN/signature.");
        return buildA4Pdf(lines);
    }

    public byte[] renderFinancialNotePdf(FinancialNote note) {
        String heading = "CREDIT_NOTE".equalsIgnoreCase(note.getNoteType())
                ? "CREDIT NOTE"
                : "DEBIT NOTE";
        List<String> lines = new ArrayList<>();
        lines.add("TRACKORA - " + heading);
        lines.add("------------------------------------------------------------------------------");
        addWrappedField(lines, "Note Number     : ", safe(note.getNoteNumber()));
        addWrappedField(lines, "Note Type       : ", safe(note.getNoteType()));
        addWrappedField(lines, "Financial Year  : ", safe(note.getFinancialYear()));
        addWrappedField(lines, "Issue Date      : ", note.getIssuedAt() != null ? DATE_FMT.format(note.getIssuedAt()) : "-");
        addWrappedField(lines, "Orig. Invoice # : ", safe(note.getOriginalInvoiceNumber(), note.getInvoiceId().toString()));
        addWrappedField(lines, "Orig. Inv. Date : ", note.getOriginalInvoiceIssuedAt() != null ? DATE_FMT.format(note.getOriginalInvoiceIssuedAt()) : "-");
        addWrappedField(lines, "Reason          : ", safe(note.getReason()));
        lines.add("");
        lines.add("SUPPLIER SNAPSHOT");
        addWrappedField(lines, "Legal Name      : ", safe(note.getSupplierLegalName(), "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED"));
        addWrappedField(lines, "Supplier GSTIN  : ", safe(note.getSupplierGstin(), "PENDING OWNER/CA CONFIRMATION"));
        lines.add("");
        lines.add("RECIPIENT SNAPSHOT");
        addWrappedField(lines, "Organisation    : ", safe(note.getBillingOrgName(), "-"));
        addWrappedField(lines, "Customer GSTIN  : ", safe(note.getBillingGstin(), "Unregistered / Not Provided"));
        lines.add("");
        lines.add("ADJUSTMENT BREAKDOWN (" + safe(note.getCurrency(), "INR") + ")");
        addWrappedField(lines, "Taxable Adj.    : ", "INR " + formatInr(note.getTaxablePaise()));
        addWrappedField(lines, "Tax Type / Rate : ", safe(note.getTaxType()) + " @ " + note.getGstRatePct() + "%");
        addWrappedField(lines, "CGST            : ", "INR " + formatInr(note.getCgstPaise()));
        addWrappedField(lines, "SGST            : ", "INR " + formatInr(note.getSgstPaise()));
        addWrappedField(lines, "IGST            : ", "INR " + formatInr(note.getIgstPaise()));
        addWrappedField(lines, "TOTAL ADJUSTMENT: ", "INR " + formatInr(note.getTotalPaise()));
        lines.add("");
        lines.add("------------------------------------------------------------------------------");
        lines.add("System-generated from persisted Trackora financial note snapshot.");
        return buildA4Pdf(lines);
    }

    private void addWrappedField(List<String> lines, String label, String value) {
        int contentWidth = Math.max(20, MAX_LINE_CHARS - label.length());
        String indent = " ".repeat(label.length());
        String remaining = value != null ? value.trim() : "-";
        boolean first = true;
        while (remaining.length() > contentWidth) {
            int breakIdx = remaining.lastIndexOf(' ', contentWidth);
            if (breakIdx <= 0) {
                breakIdx = contentWidth;
            }
            String chunk = remaining.substring(0, breakIdx).trim();
            lines.add((first ? label : indent) + chunk);
            remaining = remaining.substring(breakIdx).trim();
            first = false;
        }
        lines.add((first ? label : indent) + remaining);
    }

    private byte[] buildA4Pdf(List<String> allLines) {
        List<List<String>> pages = new ArrayList<>();
        for (int i = 0; i < allLines.size(); i += LINES_PER_PAGE) {
            pages.add(allLines.subList(i, Math.min(allLines.size(), i + LINES_PER_PAGE)));
        }
        if (pages.isEmpty()) {
            pages.add(List.of(""));
        }

        // Object layout: 1=Catalog, 2=Pages, 3=Font, then per page: PageObj + ContentObj
        List<byte[]> objects = new ArrayList<>();
        StringBuilder kids = new StringBuilder();
        for (int p = 0; p < pages.size(); p++) {
            int pageObjNum = 4 + p * 2;
            if (p > 0) kids.append(" ");
            kids.append(pageObjNum).append(" 0 R");
        }

        objects.add("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
        objects.add(("2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + pages.size() + " >>\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        objects.add("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));

        for (int p = 0; p < pages.size(); p++) {
            int pageObjNum = 4 + p * 2;
            int contentObjNum = pageObjNum + 1;
            List<String> pageLines = pages.get(p);

            StringBuilder stream = new StringBuilder();
            stream.append("BT\n/F1 9.5 Tf\n48 790 Td\n15 TL\n");
            for (int i = 0; i < pageLines.size(); i++) {
                String escaped = escapePdfText(pageLines.get(i));
                if (i == 0) {
                    stream.append("(").append(escaped).append(") Tj\n");
                } else {
                    stream.append("T* (").append(escaped).append(") Tj\n");
                }
            }
            stream.append("ET\n");
            byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

            objects.add((pageObjNum + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents "
                    + contentObjNum + " 0 R >>\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
            objects.add((contentObjNum + " 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n"
                    + new String(contentBytes, StandardCharsets.ISO_8859_1)
                    + "endstream\nendobj\n").getBytes(StandardCharsets.ISO_8859_1));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
        List<Integer> offsets = new ArrayList<>();
        for (byte[] obj : objects) {
            offsets.add(out.size());
            out.writeBytes(obj);
        }
        int xrefPos = out.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(objects.size() + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int off : offsets) {
            xref.append(String.format("%010d 00000 n \n", off));
        }
        xref.append("trailer\n<< /Size ").append(objects.size() + 1).append(" /Root 1 0 R >>\n");
        xref.append("startxref\n").append(xrefPos).append("\n%%EOF\n");
        out.writeBytes(xref.toString().getBytes(StandardCharsets.ISO_8859_1));
        return out.toByteArray();
    }

    private String escapePdfText(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replaceAll("[^\\x20-\\x7E]", " ");
    }

    private String formatInr(long paise) {
        return BigDecimal.valueOf(paise, 2).toPlainString();
    }

    private String safe(String value) {
        return safe(value, "-");
    }

    private String safe(String value, String fallback) {
        return (value != null && !value.isBlank()) ? value.trim() : (fallback != null ? fallback : "-");
    }
}
