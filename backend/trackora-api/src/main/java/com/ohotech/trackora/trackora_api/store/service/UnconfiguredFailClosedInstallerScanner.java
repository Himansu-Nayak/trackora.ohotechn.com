package com.ohotech.trackora.trackora_api.store.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Fail-closed default installer scanner when no real AV/Authenticode engine is configured.
 * Never simulates a CLEAN scan result.
 */
@Component
@ConditionalOnProperty(name = "trackora.store.clamav-command", havingValue = "", matchIfMissing = true)
public class UnconfiguredFailClosedInstallerScanner implements InstallerSecurityScanner {

    @Override
    public ScanOutcome scanInstaller(String filename, byte[] content) {
        return new ScanOutcome(
                "UNCONFIGURED_SCANNER",
                "SCAN_PENDING",
                "UNVERIFIED",
                null,
                "No malware/Authenticode scanner is configured; installer remains quarantined/unpublished."
        );
    }
}
