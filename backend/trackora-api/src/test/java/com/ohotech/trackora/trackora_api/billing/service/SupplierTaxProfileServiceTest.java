package com.ohotech.trackora.trackora_api.billing.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupplierTaxProfileServiceTest {

    private static final LocalDate ISSUE_DATE = LocalDate.of(2026, 5, 10);

    @Test
    void shouldReturnProvisionalWhenGstRegistrationDisabled() {
        var svc = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "998314", false, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", svc.resolveSnapshotForDate(ISSUE_DATE).documentNature());
    }

    @Test
    void shouldReturnProvisionalWhenTaxProfileApprovalDisabled() {
        var svc = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, false, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", svc.resolveSnapshotForDate(ISSUE_DATE).documentNature());
    }

    @Test
    void shouldReturnProvisionalWhenGstinMissingOrInvalid() {
        var missing = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", missing.resolveSnapshotForDate(ISSUE_DATE).documentNature());
        assertNull(missing.resolveSnapshotForDate(ISSUE_DATE).gstin());

        var invalid = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "INVALID123", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", invalid.resolveSnapshotForDate(ISSUE_DATE).documentNature());
        assertNull(invalid.resolveSnapshotForDate(ISSUE_DATE).gstin());
    }

    @Test
    void shouldReturnProvisionalWhenSacMissingOrInvalid() {
        var missing = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", missing.resolveSnapshotForDate(ISSUE_DATE).documentNature());
        assertNull(missing.resolveSnapshotForDate(ISSUE_DATE).sacCode());

        var invalid = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "ABC", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", invalid.resolveSnapshotForDate(ISSUE_DATE).documentNature());
        assertNull(invalid.resolveSnapshotForDate(ISSUE_DATE).sacCode());
    }

    @Test
    void shouldReturnProvisionalWhenSupplierLegalNameAddressOrStateMissing() {
        var noName = buildService("", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", noName.resolveSnapshotForDate(ISSUE_DATE).documentNature());

        var noAddress = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "", "ODISHA", "998314", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", noAddress.resolveSnapshotForDate(ISSUE_DATE).documentNature());

        var noState = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "", "998314", true, true, "2026-04-01", false);
        assertEquals("PROVISIONAL_COMMERCIAL", noState.resolveSnapshotForDate(ISSUE_DATE).documentNature());
    }

    @Test
    void shouldRespectRegistrationEffectiveDateAndExplicitApproval() {
        var svc = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, true, "2026-05-01", true);

        assertEquals("PROVISIONAL_COMMERCIAL", svc.resolveSnapshotForDate(LocalDate.of(2026, 4, 30)).documentNature());
        var valid = svc.resolveSnapshotForDate(LocalDate.of(2026, 5, 1));
        assertEquals("TAX_INVOICE", valid.documentNature());
        assertEquals("21AAAAA0000A1Z5", valid.gstin());
        assertEquals("998314", valid.sacCode());
        assertTrue(valid.reverseChargeApplicable());

        var normal = buildService("COGNISOFTOHO TECHNOLOGIES PRIVATE LIMITED", "21AAAAA0000A1Z5", "Plot 12, Bhubaneswar", "ODISHA", "998314", true, true, "", false);
        assertFalse(normal.resolveSnapshotForDate(ISSUE_DATE).reverseChargeApplicable());
    }

    private SupplierTaxProfileService buildService(
            String legalName,
            String gstin,
            String address,
            String state,
            String sac,
            boolean gstRegistered,
            boolean approved,
            String effectiveFrom,
            boolean reverseCharge
    ) {
        return new SupplierTaxProfileService(
                legalName, gstin, address, state, sac, gstRegistered, approved, effectiveFrom, reverseCharge
        );
    }
}
