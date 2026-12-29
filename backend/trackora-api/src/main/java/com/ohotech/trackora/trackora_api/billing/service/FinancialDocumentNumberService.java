package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.billing.entity.DocumentSequence;
import com.ohotech.trackora.trackora_api.billing.repository.DocumentSequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class FinancialDocumentNumberService {

    public static final int MAX_GST_DOC_NUMBER_LENGTH = 16;
    private static final Pattern PERMITTED_GST_DOC_PATTERN = Pattern.compile("^[A-Z0-9/-]{1,16}$");
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final DocumentSequenceRepository sequenceRepository;

    public FinancialDocumentNumberService(DocumentSequenceRepository sequenceRepository) {
        this.sequenceRepository = sequenceRepository;
    }

    /**
     * Resolves Indian financial year in compact 2-digit format (e.g. {@code 26-27})
     * so generated document numbers stay within the 16-character GST limit.
     */
    public static String resolveIndianFinancialYear(Instant instant) {
        ZonedDateTime zdt = (instant != null ? instant : Instant.now()).atZone(IST);
        int year = zdt.getYear();
        int month = zdt.getMonthValue();
        int startYear = month >= 4 ? year : year - 1;
        return String.format("%02d-%02d", startYear % 100, (startYear + 1) % 100);
    }

    @Transactional
    public String allocateNextNumber(String docType, String prefix, String financialYear) {
        String cleanPrefix = prefix != null ? prefix.trim().toUpperCase() : "DOC";
        String cleanFy = financialYear != null ? financialYear.trim() : resolveIndianFinancialYear(Instant.now());
        String candidate;
        if (sequenceRepository == null) {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 5).toUpperCase();
            candidate = String.format("%s/%s/%s", cleanPrefix, cleanFy, suffix);
        } else {
            sequenceRepository.ensureSequenceRowExists(docType, cleanFy);
            DocumentSequence seq = sequenceRepository.findForUpdate(docType, cleanFy)
                    .orElseGet(() -> sequenceRepository.save(new DocumentSequence(docType, cleanFy, 0L)));
            long nextVal = seq.next();
            sequenceRepository.save(seq);
            candidate = String.format("%s/%s/%05d", cleanPrefix, cleanFy, nextVal);
        }
        validateDocumentNumber(candidate);
        return candidate;
    }

    public static void validateDocumentNumber(String docNumber) {
        if (docNumber == null || docNumber.length() > MAX_GST_DOC_NUMBER_LENGTH
                || !PERMITTED_GST_DOC_PATTERN.matcher(docNumber).matches()) {
            throw new IllegalStateException(
                    "Generated document number violates GST 16-character format rules: " + docNumber
            );
        }
    }
}
