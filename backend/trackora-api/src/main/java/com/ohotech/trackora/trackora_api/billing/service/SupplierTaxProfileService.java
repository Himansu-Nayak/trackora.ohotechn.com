package com.ohotech.trackora.trackora_api.billing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Evaluates explicit supplier GST registration and tax-profile approval.
 *
 * <p>Never infers tax-invoice eligibility merely from non-empty GSTIN/SAC values:
 * both {@code gstRegistered} and {@code taxProfileApproved} must be explicitly enabled
 * by the owner/CA, with valid supplier particulars and effective registration date.
 */
@Service
public class SupplierTaxProfileService {

    private static final Pattern GSTIN_PATTERN = Pattern.compile("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$");
    private static final Pattern SAC_PATTERN = Pattern.compile("^[0-9]{4,8}$");
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final String legalName;
    private final String gstin;
    private final String address;
    private final String state;
    private final String sacCode;
    private final boolean gstRegistered;
    private final boolean taxProfileApproved;
    private final LocalDate registrationEffectiveFrom;
    private final boolean reverseChargeApplicable;

    public SupplierTaxProfileService(
            @Value("${trackora.billing.company-legal-name:COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED}") String legalName,
            @Value("${trackora.billing.company-gstin:}") String gstin,
            @Value("${trackora.billing.company-address:}") String address,
            @Value("${trackora.billing.company-state:ODISHA}") String state,
            @Value("${trackora.billing.sac-code:}") String sacCode,
            @Value("${trackora.billing.gst-registered:false}") boolean gstRegistered,
            @Value("${trackora.billing.tax-profile-approved:false}") boolean taxProfileApproved,
            @Value("${trackora.billing.gst-registration-effective-from:}") String effectiveFromRaw,
            @Value("${trackora.billing.reverse-charge-applicable:false}") boolean reverseChargeApplicable
    ) {
        this.legalName = legalName != null ? legalName.trim() : "";
        this.gstin = gstin != null ? gstin.trim().toUpperCase(Locale.ROOT) : "";
        this.address = address != null ? address.trim() : "";
        this.state = state != null ? state.trim() : "";
        this.sacCode = sacCode != null ? sacCode.trim() : "";
        this.gstRegistered = gstRegistered;
        this.taxProfileApproved = taxProfileApproved;
        this.registrationEffectiveFrom = (effectiveFromRaw != null && !effectiveFromRaw.isBlank())
                ? LocalDate.parse(effectiveFromRaw.trim())
                : null;
        this.reverseChargeApplicable = reverseChargeApplicable;
    }

    public SupplierTaxSnapshot resolveSnapshotForDate(LocalDate issueDateIst) {
        LocalDate effectiveDate = issueDateIst != null ? issueDateIst : LocalDate.now(IST);
        boolean validGstin = !gstin.isBlank() && GSTIN_PATTERN.matcher(gstin).matches();
        boolean validSac = !sacCode.isBlank() && SAC_PATTERN.matcher(sacCode).matches();
        boolean effective = registrationEffectiveFrom == null || !effectiveDate.isBefore(registrationEffectiveFrom);
        boolean eligible = gstRegistered
                && taxProfileApproved
                && !legalName.isBlank()
                && !address.isBlank()
                && !state.isBlank()
                && validGstin
                && validSac
                && effective;

        return new SupplierTaxSnapshot(
                legalName.isBlank() ? "COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED" : legalName,
                validGstin ? gstin : null,
                address.isBlank() ? null : address,
                state.isBlank() ? null : state,
                validSac ? sacCode : null,
                eligible ? "TAX_INVOICE" : "PROVISIONAL_COMMERCIAL",
                reverseChargeApplicable
        );
    }

    public record SupplierTaxSnapshot(
            String legalName,
            String gstin,
            String address,
            String state,
            String sacCode,
            String documentNature,
            boolean reverseChargeApplicable
    ) {
    }
}
