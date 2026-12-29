package com.ohotech.trackora.trackora_api.support.controller;

import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import com.ohotech.trackora.trackora_api.support.entity.SupportTicket;
import com.ohotech.trackora.trackora_api.support.entity.SupportTicketMessage;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketMessageRepository;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/support/tickets")
public class SupportTicketController {

    private final SupportTicketRepository ticketRepository;
    private final SupportTicketMessageRepository messageRepository;

    public SupportTicketController(
            SupportTicketRepository ticketRepository,
            SupportTicketMessageRepository messageRepository
    ) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
    }

    @GetMapping
    public List<SupportTicket> listTickets(@AuthenticationPrincipal TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        if (isPlatformSupport(principal)) {
            return ticketRepository.findAllByOrderByCreatedAtDesc();
        }
        if (principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return ticketRepository.findAllByOrganisationIdOrderByCreatedAtDesc(principal.organisationId());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<SupportTicket> createTicket(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateTicketRequest request
    ) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required to create a support ticket.");
        }
        String priority = request.priority() != null ? request.priority().trim().toUpperCase(Locale.ROOT) : "MEDIUM";
        String category = request.category() != null ? request.category().trim().toUpperCase(Locale.ROOT) : "GENERAL";

        SupportTicket ticket = ticketRepository.save(
                new SupportTicket(
                        principal.organisationId(),
                        principal.userId(),
                        request.subject().trim(),
                        request.description().trim(),
                        priority,
                        category
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ticket);
    }

    @GetMapping("/{ticketId}/messages")
    public List<SupportTicketMessage> listMessages(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID ticketId
    ) {
        SupportTicket ticket = resolveAuthorizedTicket(principal, ticketId);
        List<SupportTicketMessage> all = messageRepository.findAllByTicketIdOrderByCreatedAtAsc(ticket.getId());
        if (isPlatformSupport(principal)) {
            return all;
        }
        return all.stream().filter(m -> !m.isInternal()).toList();
    }

    @PostMapping("/{ticketId}/messages")
    @Transactional
    public ResponseEntity<SupportTicketMessage> addMessage(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID ticketId,
            @Valid @RequestBody AddTicketMessageRequest request
    ) {
        SupportTicket ticket = resolveAuthorizedTicket(principal, ticketId);
        boolean internal = Boolean.TRUE.equals(request.internal()) && isPlatformSupport(principal);
        if (isPlatformSupport(principal) && !internal) {
            ticket.markFirstResponse();
            ticketRepository.save(ticket);
        }

        SupportTicketMessage saved = messageRepository.save(
                new SupportTicketMessage(
                        ticket.getId(),
                        principal.userId(),
                        principal.email(),
                        internal,
                        request.message().trim()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PatchMapping("/{ticketId}/status")
    @Transactional
    public SupportTicket updateStatus(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest request
    ) {
        SupportTicket ticket = resolveAuthorizedTicket(principal, ticketId);
        ticket.setStatus(request.status().trim().toUpperCase(Locale.ROOT));
        return ticketRepository.save(ticket);
    }

    @PatchMapping("/{ticketId}/assign")
    @Transactional
    public SupportTicket assignTicket(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID ticketId,
            @Valid @RequestBody AssignTicketRequest request
    ) {
        if (principal == null || !isPlatformSupport(principal)) {
            throw new UnauthorizedException("Support staff privileges are required to assign tickets.");
        }
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found."));
        ticket.setAssignedToUserId(request.assigneeUserId());
        if ("OPEN".equals(ticket.getStatus())) {
            ticket.setStatus("ASSIGNED");
        }
        return ticketRepository.save(ticket);
    }

    @GetMapping("/analytics")
    public SupportAnalyticsSummary getAnalytics(@AuthenticationPrincipal TrackoraPrincipal principal) {
        List<SupportTicket> tickets = listTickets(principal);
        long open = tickets.stream().filter(t -> "OPEN".equals(t.getStatus())).count();
        long inProgress = tickets.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus()) || "ASSIGNED".equals(t.getStatus())).count();
        long resolved = tickets.stream().filter(t -> "RESOLVED".equals(t.getStatus()) || "CLOSED".equals(t.getStatus())).count();
        long highPriority = tickets.stream().filter(t -> "HIGH".equals(t.getPriority()) || "CRITICAL".equals(t.getPriority())).count();
        return new SupportAnalyticsSummary(tickets.size(), open, inProgress, resolved, highPriority);
    }

    @PostMapping("/{ticketId}/satisfaction")
    @Transactional
    public SupportTicket submitSatisfaction(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID ticketId,
            @Valid @RequestBody SatisfactionRequest request
    ) {
        SupportTicket ticket = resolveAuthorizedTicket(principal, ticketId);
        ticket.setSatisfactionRating(request.rating());
        if (request.feedback() != null) {
            ticket.setSatisfactionFeedback(request.feedback().trim());
        }
        return ticketRepository.save(ticket);
    }

    public record SatisfactionRequest(
            @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5) int rating,
            String feedback
    ) {
    }

    public record AssignTicketRequest(@jakarta.validation.constraints.NotNull UUID assigneeUserId) {
    }

    public record SupportAnalyticsSummary(
            long totalTickets,
            long openTickets,
            long inProgressTickets,
            long resolvedTickets,
            long highPriorityTickets
    ) {
    }

    private SupportTicket resolveAuthorizedTicket(TrackoraPrincipal principal, UUID ticketId) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        if (isPlatformSupport(principal)) {
            return ticketRepository.findById(ticketId)
                    .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found."));
        }
        if (principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return ticketRepository.findByIdAndOrganisationId(ticketId, principal.organisationId())
                .orElseThrow(() -> new ResourceNotFoundException("Support ticket not found for your organisation."));
    }

    private boolean isPlatformSupport(TrackoraPrincipal principal) {
        return principal.role() == UserRole.PLATFORM_SUPER_ADMIN || principal.role() == UserRole.SUPPORT;
    }

    public record CreateTicketRequest(
            @NotBlank String subject,
            @NotBlank String description,
            String priority,
            String category
    ) {
    }

    public record AddTicketMessageRequest(
            @NotBlank String message,
            Boolean internal
    ) {
    }

    public record UpdateTicketStatusRequest(@NotBlank String status) {
    }
}
