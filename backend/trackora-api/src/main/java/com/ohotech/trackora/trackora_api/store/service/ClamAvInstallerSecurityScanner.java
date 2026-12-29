package com.ohotech.trackora.trackora_api.store.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Executes an external ClamAV ({@code clamscan}) binary on a temporary file.
 * Fails closed ({@code SCAN_FAILED} / {@code QUARANTINED}) on any missing binary, timeout, or error.
 */
@Component
@ConditionalOnExpression("!'${trackora.store.clamav-command:}'.isBlank()")
public class ClamAvInstallerSecurityScanner implements InstallerSecurityScanner {

    private final String clamavCommand;
    private final long timeoutSeconds;

    public ClamAvInstallerSecurityScanner(
            @Value("${trackora.store.clamav-command:}") String clamavCommand,
            @Value("${trackora.store.clamav-timeout-seconds:30}") long timeoutSeconds
    ) {
        this.clamavCommand = clamavCommand != null ? clamavCommand.trim() : "";
        this.timeoutSeconds = Math.max(5L, timeoutSeconds);
    }

    @Override
    public ScanOutcome scanInstaller(String filename, byte[] content) {
        if (clamavCommand.isBlank()) {
            return new ScanOutcome("CLAMAV", "SCAN_PENDING", "UNVERIFIED", null,
                    "ClamAV command is blank; failing closed.");
        }
        Path tempFile = null;
        try {
            String suffix = (filename != null && filename.toLowerCase().endsWith(".exe")) ? ".exe" : ".msi";
            tempFile = Files.createTempFile("trackora-scan-", suffix);
            Files.write(tempFile, content);

            Process process = new ProcessBuilder(List.of(clamavCommand, "--no-summary", tempFile.toAbsolutePath().toString()))
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new ScanOutcome("CLAMAV", "SCAN_FAILED", "UNVERIFIED", null,
                        "ClamAV scan timed out after " + timeoutSeconds + "s; installer quarantined.");
            }
            int exit = process.exitValue();
            if (exit == 0) {
                return new ScanOutcome("CLAMAV", "CLEAN", "UNVERIFIED", null,
                        "ClamAV reported 0 threats (Authenticode signature still requires verification).");
            }
            if (exit == 1) {
                return new ScanOutcome("CLAMAV", "INFECTED", "UNVERIFIED", null,
                        "ClamAV detected malware (exit=1); installer quarantined.");
            }
            return new ScanOutcome("CLAMAV", "SCAN_FAILED", "UNVERIFIED", null,
                    "ClamAV exited with error code " + exit + "; failing closed.");
        } catch (Exception ex) {
            return new ScanOutcome("CLAMAV", "SCAN_FAILED", "UNVERIFIED", null,
                    "ClamAV execution failed: " + ex.getClass().getSimpleName());
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
