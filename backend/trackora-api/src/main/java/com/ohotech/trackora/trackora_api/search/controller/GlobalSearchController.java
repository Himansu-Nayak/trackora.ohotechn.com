package com.ohotech.trackora.trackora_api.search.controller;

import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.documents.repository.DocumentRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/search")
public class GlobalSearchController {

    private final EmployeeRepository employeeRepository;
    private final SupportTicketRepository ticketRepository;
    private final DocumentRepository documentRepository;
    private final LeadRepository leadRepository;

    public GlobalSearchController(
            EmployeeRepository employeeRepository,
            SupportTicketRepository ticketRepository,
            DocumentRepository documentRepository,
            LeadRepository leadRepository
    ) {
        this.employeeRepository = employeeRepository;
        this.ticketRepository = ticketRepository;
        this.documentRepository = documentRepository;
        this.leadRepository = leadRepository;
    }

    @GetMapping
    public List<SearchResultItem> search(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestParam("q") String query
    ) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.length() < 2) {
            return List.of();
        }

        List<SearchResultItem> results = new ArrayList<>();
        UUID orgId = principal.organisationId();

        if (orgId != null) {
            employeeRepository.findAllByOrganisationIdOrderByFullNameAsc(orgId).stream()
                    .filter(e -> e.getFullName().toLowerCase(Locale.ROOT).contains(q)
                            || e.getEmail().toLowerCase(Locale.ROOT).contains(q))
                    .limit(10)
                    .forEach(e -> results.add(new SearchResultItem("EMPLOYEE", e.getId().toString(), e.getFullName(), e.getEmail(), "/dashboard/employees")));

            ticketRepository.findAllByOrganisationIdOrderByCreatedAtDesc(orgId).stream()
                    .filter(t -> t.getSubject().toLowerCase(Locale.ROOT).contains(q)
                            || t.getTicketCode().toLowerCase(Locale.ROOT).contains(q))
                    .limit(10)
                    .forEach(t -> results.add(new SearchResultItem("SUPPORT_TICKET", t.getId().toString(), t.getTicketCode() + " · " + t.getSubject(), t.getStatus(), "/dashboard/support")));

            documentRepository.findAllByOrganisationIdOrderByCreatedAtDesc(orgId).stream()
                    .filter(d -> d.getOriginalFilename().toLowerCase(Locale.ROOT).contains(q))
                    .limit(10)
                    .forEach(d -> results.add(new SearchResultItem("DOCUMENT", d.getId().toString(), d.getOriginalFilename(), d.getCategory(), "/dashboard/documents")));
        }

        if (principal.role() == UserRole.PLATFORM_SUPER_ADMIN
                || principal.role() == UserRole.SALES_MANAGER
                || principal.role() == UserRole.SALES_EXECUTIVE) {
            leadRepository.findAllByOrderByCreatedAtDesc().stream()
                    .filter(l -> l.getOrganisationName().toLowerCase(Locale.ROOT).contains(q)
                            || l.getEmail().toLowerCase(Locale.ROOT).contains(q))
                    .limit(10)
                    .forEach(l -> results.add(new SearchResultItem("LEAD", l.getId().toString(), l.getOrganisationName(), l.getStatus(), "/dashboard/crm")));
        }

        return results;
    }

    public record SearchResultItem(
            String type,
            String id,
            String title,
            String subtitle,
            String href
    ) {
    }
}
