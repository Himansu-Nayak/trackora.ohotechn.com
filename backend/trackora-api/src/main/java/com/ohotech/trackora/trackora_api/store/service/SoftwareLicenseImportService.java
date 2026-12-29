package com.ohotech.trackora.trackora_api.store.service;

import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareAuditEvent;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseImportBatch;
import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareAuditEventRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseImportBatchRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareLicenseKeyRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareProductRepository;
import com.ohotech.trackora.trackora_api.store.repository.SoftwareSubscriptionPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class SoftwareLicenseImportService {

    private static final int MAX_ROWS_PER_BATCH = 5000;

    private final SoftwareLicenseKeyRepository keyRepository;
    private final SoftwareLicenseImportBatchRepository batchRepository;
    private final SoftwareProductRepository productRepository;
    private final SoftwareSubscriptionPlanRepository planRepository;
    private final LicenseKeyCryptoService cryptoService;
    private final SoftwareAuditEventRepository auditRepository;

    public SoftwareLicenseImportService(
            SoftwareLicenseKeyRepository keyRepository,
            SoftwareLicenseImportBatchRepository batchRepository,
            SoftwareProductRepository productRepository,
            SoftwareSubscriptionPlanRepository planRepository,
            LicenseKeyCryptoService cryptoService,
            SoftwareAuditEventRepository auditRepository
    ) {
        this.keyRepository = keyRepository;
        this.batchRepository = batchRepository;
        this.productRepository = productRepository;
        this.planRepository = planRepository;
        this.cryptoService = cryptoService;
        this.auditRepository = auditRepository;
    }

    /**
     * Parses CSV rows ({@code productCode,planCode,licenseKey}) in dry-run or confirmed mode.
     * Never exposes plaintext keys in the preview or audit logs.
     */
    @Transactional
    public ImportResult importCsvRows(
            String filename,
            String csvContent,
            boolean confirmCommit,
            TrackoraPrincipal actor
    ) {
        if (filename == null || (!filename.toLowerCase(Locale.ROOT).endsWith(".csv") && !filename.toLowerCase(Locale.ROOT).endsWith(".txt"))) {
            throw new IllegalArgumentException("Only validated UTF-8 CSV/TXT inventory imports are accepted in this endpoint.");
        }
        if (csvContent == null || csvContent.isBlank()) {
            throw new IllegalArgumentException("Import content cannot be empty.");
        }
        String[] rawLines = csvContent.split("\\r?\\n");
        if (rawLines.length > MAX_ROWS_PER_BATCH) {
            throw new IllegalArgumentException("Row count exceeds maximum batch limit of " + MAX_ROWS_PER_BATCH + ".");
        }
        List<String[]> parsedRows = new ArrayList<>();
        for (int i = 0; i < rawLines.length; i++) {
            String line = rawLines[i].trim();
            if (line.isEmpty()) continue;
            if (i == 0 && line.toLowerCase(Locale.ROOT).startsWith("product")) continue;
            parsedRows.add(line.split(",", -1));
        }
        return processNormalizedRows(filename, parsedRows, 0, 1, 2, confirmCommit, actor);
    }

    /**
     * Parses an OOXML {@code .xlsx} workbook safely in-memory (rejects macros/vbaProject.bin
     * and disables XXE), extracts rows using configurable 0-based column indices, and never
     * stores a permanent plaintext copy or exposes plaintext keys in previews.
     */
    @Transactional
    public ImportResult importXlsxBytes(
            String filename,
            byte[] xlsxBytes,
            int productCol,
            int planCol,
            int keyCol,
            boolean confirmCommit,
            TrackoraPrincipal actor
    ) {
        if (filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new IllegalArgumentException("Only .xlsx workbooks are accepted (macro-enabled .xlsm is rejected).");
        }
        if (xlsxBytes == null || xlsxBytes.length < 4
                || xlsxBytes[0] != 0x50 || xlsxBytes[1] != 0x4B || xlsxBytes[2] != 0x03 || xlsxBytes[3] != 0x04) {
            throw new IllegalArgumentException("Invalid XLSX archive header (expected ZIP PK0304).");
        }
        List<String[]> parsedRows = parseXlsxSheet1(xlsxBytes);
        if (parsedRows.size() > MAX_ROWS_PER_BATCH) {
            throw new IllegalArgumentException("Workbook row count exceeds maximum batch limit of " + MAX_ROWS_PER_BATCH + ".");
        }
        return processNormalizedRows(filename, parsedRows, productCol, planCol, keyCol, confirmCommit, actor);
    }

    private List<String[]> parseXlsxSheet1(byte[] xlsxBytes) {
        byte[] sharedStringsXml = null;
        byte[] sheet1Xml = null;
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(xlsxBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String name = entry.getName().toLowerCase(Locale.ROOT);
                if (name.contains("vbaproject")) {
                    throw new IllegalArgumentException("Macro-enabled workbooks (vbaProject) are strictly rejected.");
                }
                if ("xl/sharedstrings.xml".equals(name)) {
                    sharedStringsXml = zis.readAllBytes();
                } else if ("xl/worksheets/sheet1.xml".equals(name)) {
                    sheet1Xml = zis.readAllBytes();
                }
            }
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Failed to read XLSX archive safely.");
        }
        if (sheet1Xml == null) {
            throw new IllegalArgumentException("Workbook is missing xl/worksheets/sheet1.xml.");
        }

        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            dbf.setXIncludeAware(false);
            dbf.setExpandEntityReferences(false);

            List<String> sharedStrings = new ArrayList<>();
            if (sharedStringsXml != null) {
                Document ssDoc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(sharedStringsXml));
                NodeList siNodes = ssDoc.getElementsByTagName("si");
                for (int i = 0; i < siNodes.getLength(); i++) {
                    sharedStrings.add(siNodes.item(i).getTextContent());
                }
            }

            Document sheetDoc = dbf.newDocumentBuilder().parse(new ByteArrayInputStream(sheet1Xml));
            NodeList rowNodes = sheetDoc.getElementsByTagName("row");
            List<String[]> rows = new ArrayList<>();
            for (int r = 0; r < rowNodes.getLength(); r++) {
                Element rowEl = (Element) rowNodes.item(r);
                NodeList cellNodes = rowEl.getElementsByTagName("c");
                Map<Integer, String> rowMap = new HashMap<>();
                int maxCol = -1;
                for (int c = 0; c < cellNodes.getLength(); c++) {
                    Element cellEl = (Element) cellNodes.item(c);
                    String ref = cellEl.getAttribute("r");
                    int colIdx = ref != null && !ref.isBlank() ? columnRefToIndex(ref) : c;
                    maxCol = Math.max(maxCol, colIdx);
                    String type = cellEl.getAttribute("t");
                    NodeList vNodes = cellEl.getElementsByTagName("v");
                    String rawVal = vNodes.getLength() > 0 ? vNodes.item(0).getTextContent() : "";
                    if ("s".equals(type) && !rawVal.isBlank()) {
                        int idx = Integer.parseInt(rawVal.trim());
                        rawVal = (idx >= 0 && idx < sharedStrings.size()) ? sharedStrings.get(idx) : "";
                    } else if ("inlineStr".equals(type)) {
                        NodeList isNodes = cellEl.getElementsByTagName("t");
                        rawVal = isNodes.getLength() > 0 ? isNodes.item(0).getTextContent() : "";
                    }
                    rowMap.put(colIdx, rawVal != null ? rawVal.trim() : "");
                }
                if (maxCol < 0) continue;
                String[] cols = new String[maxCol + 1];
                for (int k = 0; k <= maxCol; k++) {
                    cols[k] = rowMap.getOrDefault(k, "");
                }
                if (r == 0 && cols.length > 0 && cols[0].toLowerCase(Locale.ROOT).startsWith("product")) {
                    continue;
                }
                rows.add(cols);
            }
            return rows;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid XLSX XML structure.");
        }
    }

    private int columnRefToIndex(String cellRef) {
        int col = 0;
        for (int i = 0; i < cellRef.length(); i++) {
            char ch = cellRef.charAt(i);
            if (Character.isLetter(ch)) {
                col = col * 26 + (Character.toUpperCase(ch) - 'A' + 1);
            } else {
                break;
            }
        }
        return Math.max(0, col - 1);
    }

    private ImportResult processNormalizedRows(
            String filename,
            List<String[]> parsedRows,
            int productCol,
            int planCol,
            int keyCol,
            boolean confirmCommit,
            TrackoraPrincipal actor
    ) {

        Set<String> seenFingerprintsInFile = new HashSet<>();
        List<ImportPreviewRow> previewRows = new ArrayList<>();
        List<SoftwareLicenseKey> toSave = new ArrayList<>();
        int totalRows = 0;
        int importedCount = 0;
        int duplicateCount = 0;
        int quarantinedCount = 0;
        int invalidCount = 0;

        for (String[] cols : parsedRows) {
            totalRows++;
            int requiredCols = Math.max(productCol, Math.max(planCol, keyCol)) + 1;
            if (cols.length < requiredCols) {
                invalidCount++;
                previewRows.add(new ImportPreviewRow(totalRows, "", "", "****", "INVALID", "Missing expected mapped columns"));
                continue;
            }
            String productCode = cols[productCol].trim().toUpperCase(Locale.ROOT);
            String planCode = cols[planCol].trim().toUpperCase(Locale.ROOT);
            String rawKey = cols[keyCol].trim();

            if (rawKey.length() < 8 || rawKey.startsWith("=") || rawKey.startsWith("+") || rawKey.startsWith("@")) {
                invalidCount++;
                previewRows.add(new ImportPreviewRow(totalRows, productCode, planCode, "****", "INVALID", "Invalid key format or formula prefix rejected"));
                continue;
            }

            String fp = cryptoService.fingerprint(rawKey);
            List<String> candidateFps = cryptoService.allCandidateFingerprints(rawKey);
            String masked = LicenseKeyCryptoService.maskKey(rawKey);
            if (!seenFingerprintsInFile.add(fp)
                    || keyRepository.existsByHmacFingerprint(fp)
                    || keyRepository.existsByHmacFingerprintIn(candidateFps)) {
                duplicateCount++;
                previewRows.add(new ImportPreviewRow(totalRows, productCode, planCode, masked, "DUPLICATE", "Duplicate license key detected"));
                continue;
            }

            var productOpt = productRepository.findByCode(productCode);
            if (productOpt.isEmpty()) {
                quarantinedCount++;
                previewRows.add(new ImportPreviewRow(totalRows, productCode, planCode, masked, "QUARANTINED", "Unmapped product code"));
                continue;
            }
            var product = productOpt.get();
            UUID planId = planCode.isBlank() ? null : planRepository.findByCode(planCode).map(p -> p.getId()).orElse(null);
            if (!planCode.isBlank() && planId == null) {
                quarantinedCount++;
                String encrypted = cryptoService.encrypt(rawKey);
                toSave.add(new SoftwareLicenseKey(
                        product.getId(), null, null, null, encrypted,
                        cryptoService.getKeyVersion(), fp, masked,
                        LicenseKeyCryptoService.extractLast4(rawKey), "QUARANTINED"
                ));
                previewRows.add(new ImportPreviewRow(totalRows, productCode, planCode, masked, "QUARANTINED", "Unmapped plan code; quarantined"));
                continue;
            }

            String encrypted = cryptoService.encrypt(rawKey);
            toSave.add(new SoftwareLicenseKey(
                    product.getId(), null, planId, null, encrypted,
                    cryptoService.getKeyVersion(), fp, masked,
                    LicenseKeyCryptoService.extractLast4(rawKey), "AVAILABLE"
            ));
            importedCount++;
            previewRows.add(new ImportPreviewRow(totalRows, productCode, planCode, masked, "AVAILABLE", "Ready to import"));
        }

        SoftwareLicenseImportBatch batch = batchRepository.save(new SoftwareLicenseImportBatch(
                filename,
                actor.userId(),
                !confirmCommit,
                totalRows,
                importedCount,
                duplicateCount,
                quarantinedCount,
                invalidCount,
                confirmCommit ? "CONFIRMED" : "PREVIEWED"
        ));

        if (confirmCommit && !toSave.isEmpty()) {
            List<SoftwareLicenseKey> attached = toSave.stream()
                    .map(k -> new SoftwareLicenseKey(
                            k.getProductId(), k.getVariantId(), k.getPlanId(), batch.getId(),
                            k.getEncryptedKey(), k.getKeyVersion(), k.getHmacFingerprint(),
                            k.getMaskedKey(), k.getLast4(), k.getStatus()
                    ))
                    .toList();
            keyRepository.saveAll(attached);
        }

        if (auditRepository != null) {
            auditRepository.save(new SoftwareAuditEvent(
                    null,
                    actor.userId(),
                    actor.email(),
                    confirmCommit ? "LICENSE_IMPORT_CONFIRMED" : "LICENSE_IMPORT_DRY_RUN",
                    "IMPORT_BATCH",
                    batch.getId().toString(),
                    "File=" + filename + ", Total=" + totalRows + ", Available=" + importedCount
                            + ", Duplicates=" + duplicateCount + ", Quarantined=" + quarantinedCount
            ));
        }

        return new ImportResult(batch, previewRows);
    }

    public record ImportPreviewRow(
            int rowNumber,
            String productCode,
            String planCode,
            String maskedKey,
            String status,
            String note
    ) {
    }

    public record ImportResult(
            SoftwareLicenseImportBatch batch,
            List<ImportPreviewRow> rows
    ) {
    }
}
