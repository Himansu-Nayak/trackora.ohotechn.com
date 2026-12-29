package com.ohotech.trackora.trackora_api.documents.controller;

import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.documents.entity.DocumentRecord;
import com.ohotech.trackora.trackora_api.documents.repository.DocumentRepository;
import com.ohotech.trackora.trackora_api.documents.service.DocumentSecurityService;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentRepository documentRepository;
    private final DocumentSecurityService securityService;
    private final SubscriptionEntitlementService entitlementService;

    public DocumentController(DocumentRepository documentRepository, DocumentSecurityService securityService) {
        this(documentRepository, securityService, null);
    }

    @Autowired
    public DocumentController(
            DocumentRepository documentRepository,
            DocumentSecurityService securityService,
            SubscriptionEntitlementService entitlementService
    ) {
        this.documentRepository = documentRepository;
        this.securityService = securityService;
        this.entitlementService = entitlementService;
    }

    @GetMapping
    public List<DocumentRecord> listDocuments(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return documentRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
    }

    @PostMapping
    public ResponseEntity<DocumentRecord> uploadDocument(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", defaultValue = "GENERAL") String category
    ) throws IOException {
        UUID orgId = requireOrgId(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        String cleanName = securityService.sanitizeFilename(file.getOriginalFilename());
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        byte[] bytes = file.getBytes();
        securityService.validateContent(contentType, bytes);

        DocumentRecord saved = documentRepository.save(
                new DocumentRecord(
                        orgId,
                        principal.userId(),
                        category.trim().toUpperCase(Locale.ROOT),
                        cleanName,
                        securityService.generateStorageKey(),
                        contentType,
                        bytes.length
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{documentId}")
    public DocumentRecord getDocument(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID documentId
    ) {
        return documentRepository.findByIdAndOrganisationId(documentId, requireOrgId(principal))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found for your organisation."));
    }

    @GetMapping("/{documentId}/download")
    public DocumentRecord authorizeDownload(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID documentId
    ) {
        DocumentRecord doc = documentRepository.findByIdAndOrganisationId(documentId, requireOrgId(principal))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found for your organisation."));
        if (!"CLEAN".equals(doc.getScanStatus())) {
            throw new IllegalArgumentException(
                    "Document cannot be downloaded until malware scanning marks it CLEAN (current status: " + doc.getScanStatus() + ")."
            );
        }
        return doc;
    }

    private UUID requireOrgId(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }
}
