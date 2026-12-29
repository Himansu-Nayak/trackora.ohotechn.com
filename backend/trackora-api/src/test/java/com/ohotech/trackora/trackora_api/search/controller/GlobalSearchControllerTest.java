package com.ohotech.trackora.trackora_api.search.controller;

import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.documents.repository.DocumentRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

class GlobalSearchControllerTest {

    @Test
    void shouldNeverQueryPlatformLeadsForCustomerOrgAdmin() {
        EmployeeRepository empRepo = mock(EmployeeRepository.class);
        SupportTicketRepository tktRepo = mock(SupportTicketRepository.class);
        DocumentRepository docRepo = mock(DocumentRepository.class);
        LeadRepository leadRepo = mock(LeadRepository.class);

        UUID orgId = UUID.randomUUID();
        when(empRepo.findAllByOrganisationIdOrderByFullNameAsc(orgId)).thenReturn(List.of());
        when(tktRepo.findAllByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(List.of());
        when(docRepo.findAllByOrganisationIdOrderByCreatedAtDesc(orgId)).thenReturn(List.of());

        GlobalSearchController controller = new GlobalSearchController(empRepo, tktRepo, docRepo, leadRepo);
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(UUID.randomUUID(), orgId, "admin@acme.com", "Admin", UserRole.ORG_ADMIN);

        controller.search(orgAdmin, "acme");

        verify(empRepo).findAllByOrganisationIdOrderByFullNameAsc(orgId);
        verifyNoInteractions(leadRepo);
    }
}
