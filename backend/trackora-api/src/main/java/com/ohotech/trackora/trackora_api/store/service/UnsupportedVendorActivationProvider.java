package com.ohotech.trackora.trackora_api.store.service;

import org.springframework.stereotype.Component;

/**
 * Truthful default activation provider when no vendor activation/revocation API is confirmed.
 * Never fabricates vendor activation or revocation success.
 */
@Component
public class UnsupportedVendorActivationProvider implements LicenseActivationProvider {

    @Override
    public String providerName() {
        return "UNSUPPORTED_MANUAL_VENDOR";
    }

    @Override
    public boolean supportsRemoteRevocation() {
        return false;
    }

    @Override
    public ActivationOutcome validateLicense(String maskedOrRef) {
        return new ActivationOutcome(false, "UNSUPPORTED", null, "Vendor activation API is not configured; offline/manual key validation applies.");
    }

    @Override
    public ActivationOutcome activateLicense(String maskedOrRef) {
        return new ActivationOutcome(false, "UNSUPPORTED", null, "Vendor activation API is not configured; customer must activate locally using the assigned key.");
    }

    @Override
    public ActivationOutcome renewLicense(String maskedOrRef) {
        return new ActivationOutcome(false, "UNSUPPORTED", null, "Vendor renewal API is not configured; manual/prepaid renewal applies.");
    }

    @Override
    public ActivationOutcome revokeLicense(String maskedOrRef) {
        return new ActivationOutcome(false, "REVOCATION_UNSUPPORTED", null, "Vendor revocation API is unavailable; manual vendor review required.");
    }
}
