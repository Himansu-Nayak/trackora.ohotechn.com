package com.ohotech.trackora.trackora_api.store.service;

public interface LicenseActivationProvider {

    String providerName();

    boolean supportsRemoteRevocation();

    ActivationOutcome validateLicense(String maskedOrRef);

    ActivationOutcome activateLicense(String maskedOrRef);

    ActivationOutcome renewLicense(String maskedOrRef);

    ActivationOutcome revokeLicense(String maskedOrRef);

    record ActivationOutcome(
            boolean supported,
            String status,
            String vendorReference,
            String message
    ) {
    }
}
