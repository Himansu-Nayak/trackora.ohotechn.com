package com.ohotech.trackora.trackora_api.store.service;

public interface InstallerSecurityScanner {

    ScanOutcome scanInstaller(String filename, byte[] content);

    record ScanOutcome(
            String scanProvider,
            String malwareScanStatus,
            String signatureStatus,
            String certificateInfo,
            String message
    ) {
    }
}
