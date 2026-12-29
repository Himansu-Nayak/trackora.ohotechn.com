package com.ohotech.trackora.trackora_api.documents.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentSecurityServiceTest {

    private final DocumentSecurityService service = new DocumentSecurityService();

    @Test
    void shouldRejectPathTraversalAndExecutableUploads() {
        assertThrows(IllegalArgumentException.class, () -> service.sanitizeFilename("../secret.pdf"));
        assertThrows(IllegalArgumentException.class, () -> service.sanitizeFilename("malware.exe"));
        assertThrows(IllegalArgumentException.class, () -> service.validateContent("application/octet-stream", new byte[]{0x4D, 0x5A, 0x00}));
        assertThrows(IllegalArgumentException.class, () -> service.validateContent("application/pdf", "not-a-pdf".getBytes()));
    }

    @Test
    void shouldAcceptValidPdfHeaderAndGenerateOpaqueStorageKey() {
        String name = service.sanitizeFilename("invoice-2026.pdf");
        assertEquals("invoice-2026.pdf", name);
        service.validateContent("application/pdf", new byte[]{'%', 'P', 'D', 'F', '-', '1', '.', '7'});
        assertTrue(service.generateStorageKey().startsWith("doc_"));
    }
}
