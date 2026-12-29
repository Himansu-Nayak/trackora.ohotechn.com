package com.ohotech.trackora.trackora_api.documents.controller;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.documents.entity.DocumentRecord;
import com.ohotech.trackora.trackora_api.documents.repository.DocumentRepository;
import com.ohotech.trackora.trackora_api.documents.service.DocumentSecurityService;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DocumentControllerTest {

    @Test
    void shouldBlockDownloadOfUnscannedPendingDocumentAndCrossTenantAccess() {
        UUID orgA = UUID.randomUUID();
        UUID docId = UUID.randomUUID();
        DocumentRecord pendingDoc = new DocumentRecord(
                orgA, UUID.randomUUID(), "GENERAL", "report.pdf", "doc_123", "application/pdf", 1024
        );

        DocumentRepository repo = mock(DocumentRepository.class);
        when(repo.findByIdAndOrganisationId(docId, orgA)).thenReturn(Optional.of(pendingDoc));

        DocumentController controller = new DocumentController(repo, new DocumentSecurityService());
        TrackoraPrincipal orgAAdmin = new TrackoraPrincipal(UUID.randomUUID(), orgA, "a@orga.com", "Admin A", UserRole.ORG_ADMIN);

        assertThrows(IllegalArgumentException.class, () -> controller.authorizeDownload(orgAAdmin, docId));

        UUID orgB = UUID.randomUUID();
        when(repo.findByIdAndOrganisationId(docId, orgB)).thenReturn(Optional.empty());
        TrackoraPrincipal orgBAdmin = new TrackoraPrincipal(UUID.randomUUID(), orgB, "b@orgb.com", "Admin B", UserRole.ORG_ADMIN);

        assertThrows(ResourceNotFoundException.class, () -> controller.authorizeDownload(orgBAdmin, docId));
    }
}
