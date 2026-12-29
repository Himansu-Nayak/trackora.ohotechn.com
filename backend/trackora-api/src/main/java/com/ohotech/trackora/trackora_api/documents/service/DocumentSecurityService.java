package com.ohotech.trackora.trackora_api.documents.service;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentSecurityService {

    public static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024L;
    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            "exe", "bat", "cmd", "sh", "ps1", "msi", "dll", "js", "vbs", "jar"
    );

    public String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename is required.");
        }
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            throw new IllegalArgumentException("Invalid filename path characters.");
        }
        String lower = filename.trim().toLowerCase(Locale.ROOT);
        int dot = lower.lastIndexOf('.');
        if (dot >= 0) {
            String ext = lower.substring(dot + 1);
            if (BLOCKED_EXTENSIONS.contains(ext)) {
                throw new IllegalArgumentException("Executable or script file uploads are prohibited.");
            }
        }
        return filename.trim();
    }

    public void validateContent(String contentType, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("Uploaded file is empty.");
        }
        if (bytes.length > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File exceeds maximum allowed size of 10 MB.");
        }
        // Reject PE/ELF/Mach-O executable magic bytes regardless of extension
        if (bytes.length >= 2 && bytes[0] == 0x4D && bytes[1] == 0x5A) {
            throw new IllegalArgumentException("Executable binary content is prohibited.");
        }
        if (bytes.length >= 4 && bytes[0] == 0x7F && bytes[1] == 'E' && bytes[2] == 'L' && bytes[3] == 'F') {
            throw new IllegalArgumentException("Executable ELF binary content is prohibited.");
        }
        if ("application/pdf".equalsIgnoreCase(contentType)) {
            if (bytes.length < 4 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
                throw new IllegalArgumentException("File content does not match PDF signature.");
            }
        }
    }

    public String generateStorageKey() {
        return "doc_" + UUID.randomUUID();
    }
}
