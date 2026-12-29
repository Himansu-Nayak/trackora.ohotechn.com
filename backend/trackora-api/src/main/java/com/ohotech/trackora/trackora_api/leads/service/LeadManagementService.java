package com.ohotech.trackora.trackora_api.leads.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.entity.LeadActivity;
import com.ohotech.trackora.trackora_api.leads.repository.LeadActivityRepository;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class LeadManagementService {

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.ofEntries(
            Map.entry("NEW", Set.of("ASSIGNED", "CONTACTED", "FOLLOW_UP", "QUALIFIED", "LOST", "REJECTED")),
            Map.entry("OTP_SENT", Set.of("EMAIL_VERIFIED", "PENDING_APPROVAL", "ASSIGNED", "CONTACTED", "LOST", "REJECTED")),
            Map.entry("EMAIL_VERIFIED", Set.of("PENDING_APPROVAL", "APPROVED", "ASSIGNED", "CONTACTED", "QUALIFIED", "LOST", "REJECTED")),
            Map.entry("PENDING_APPROVAL", Set.of("APPROVED", "ASSIGNED", "CONTACTED", "QUALIFIED", "CONVERTED", "LOST", "REJECTED")),
            Map.entry("APPROVED", Set.of("ASSIGNED", "CONTACTED", "FOLLOW_UP", "QUALIFIED", "CONVERTED", "LOST")),
            Map.entry("ASSIGNED", Set.of("CONTACTED", "FOLLOW_UP", "QUALIFIED", "CONVERTED", "LOST", "REJECTED")),
            Map.entry("CONTACTED", Set.of("FOLLOW_UP", "QUALIFIED", "CONVERTED", "LOST", "REJECTED")),
            Map.entry("FOLLOW_UP", Set.of("CONTACTED", "QUALIFIED", "CONVERTED", "LOST", "REJECTED")),
            Map.entry("QUALIFIED", Set.of("FOLLOW_UP", "CONVERTED", "LOST", "REJECTED")),
            Map.entry("CONVERTED", Set.of()),
            Map.entry("LOST", Set.of("NEW", "ASSIGNED", "FOLLOW_UP")),
            Map.entry("REJECTED", Set.of("NEW", "ASSIGNED"))
    );

    private final LeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final OrganisationRepository organisationRepository;
    private final EmailDeliveryService emailDeliveryService;
    private final AuditLogService auditLogService;

    public LeadManagementService(
            LeadRepository leadRepository,
            LeadActivityRepository activityRepository,
            UserRepository userRepository,
            OrganisationRepository organisationRepository,
            EmailDeliveryService emailDeliveryService,
            AuditLogService auditLogService
    ) {
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.organisationRepository = organisationRepository;
        this.emailDeliveryService = emailDeliveryService;
        this.auditLogService = auditLogService;
    }

    public List<Lead> listLeads(TrackoraPrincipal principal, String status, String query, Boolean overdueOnly) {
        List<Lead> base = principal.role() == UserRole.SALES_EXECUTIVE
                ? leadRepository.findAllByAssignedToUserIdOrderByCreatedAtDesc(principal.userId())
                : leadRepository.findAllByOrderByCreatedAtDesc();

        Instant now = Instant.now();
        return base.stream()
                .filter(l -> status == null || status.isBlank() || l.getStatus().equalsIgnoreCase(status.trim()))
                .filter(l -> !Boolean.TRUE.equals(overdueOnly)
                        || (l.getNextFollowUpAt() != null
                        && l.getNextFollowUpAt().isBefore(now)
                        && !"CONVERTED".equals(l.getStatus())
                        && !"LOST".equals(l.getStatus())))
                .filter(l -> {
                    if (query == null || query.isBlank()) {
                        return true;
                    }
                    String q = query.trim().toLowerCase(Locale.ROOT);
                    return (l.getOrganisationName() != null && l.getOrganisationName().toLowerCase(Locale.ROOT).contains(q))
                            || (l.getFullName() != null && l.getFullName().toLowerCase(Locale.ROOT).contains(q))
                            || (l.getEmail() != null && l.getEmail().toLowerCase(Locale.ROOT).contains(q))
                            || (l.getLeadCode() != null && l.getLeadCode().toLowerCase(Locale.ROOT).contains(q));
                })
                .toList();
    }

    @Transactional
    public Lead assignLead(UUID leadId, UUID assigneeUserId, TrackoraPrincipal actor) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        User assignee = userRepository.findById(assigneeUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignee staff member not found."));

        lead.setAssignedToUserId(assignee.getId());
        if ("NEW".equals(lead.getStatus())) {
            lead.setStatus("ASSIGNED");
        }
        Lead saved = leadRepository.save(lead);

        activityRepository.save(new LeadActivity(
                leadId,
                actor.userId(),
                actor.email(),
                "ASSIGNED",
                "Assigned to " + assignee.getFullName() + " (" + assignee.getEmail() + ")"
        ));

        emailDeliveryService.sendNotificationEmail(
                assignee.getEmail(),
                "TRACKORA CRM — Lead Assigned: " + lead.getOrganisationName(),
                "Lead " + lead.getLeadCode() + " (" + lead.getOrganisationName() + ") has been assigned to you.",
                "LEAD_ASSIGNED"
        );

        auditLogService.record(null, actor.userId(), actor.email(), "LEAD_ASSIGNED", "LEAD", leadId.toString(), "Assigned to " + assignee.getEmail());
        return saved;
    }

    @Transactional
    public Lead updateStatus(UUID leadId, String nextStatusRaw, String priority, Instant nextFollowUpAt, String lostReason, TrackoraPrincipal actor) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));

        if (nextStatusRaw != null && !nextStatusRaw.isBlank()) {
            String nextStatus = nextStatusRaw.trim().toUpperCase(Locale.ROOT);
            if (!nextStatus.equals(lead.getStatus())) {
                Set<String> allowed = ALLOWED_TRANSITIONS.getOrDefault(lead.getStatus(), Set.of());
                if (!allowed.contains(nextStatus)) {
                    throw new IllegalArgumentException(
                            "Invalid lead status transition from " + lead.getStatus() + " to " + nextStatus
                    );
                }
                if ("LOST".equals(nextStatus) && (lostReason == null || lostReason.isBlank())) {
                    throw new IllegalArgumentException("Lost reason is required when marking a lead as LOST.");
                }
                lead.setStatus(nextStatus);
                if ("LOST".equals(nextStatus)) {
                    lead.setLostReason(lostReason.trim());
                }
                activityRepository.save(new LeadActivity(
                        leadId,
                        actor.userId(),
                        actor.email(),
                        "STATUS_CHANGE",
                        "Status updated to " + nextStatus
                ));
            }
        }

        if (priority != null && !priority.isBlank()) {
            lead.setPriority(priority.trim().toUpperCase(Locale.ROOT));
        }

        if (nextFollowUpAt != null) {
            lead.setNextFollowUpAt(nextFollowUpAt);
            activityRepository.save(new LeadActivity(
                    leadId,
                    actor.userId(),
                    actor.email(),
                    "FOLLOW_UP",
                    "Follow-up scheduled for " + nextFollowUpAt
            ));
        }

        return leadRepository.save(lead);
    }

    @Transactional
    public LeadActivity addComment(UUID leadId, String comment, TrackoraPrincipal actor) {
        if (!leadRepository.existsById(leadId)) {
            throw new ResourceNotFoundException("Lead not found.");
        }
        return activityRepository.save(
                new LeadActivity(leadId, actor.userId(), actor.email(), "COMMENT", comment.trim())
        );
    }

    public List<LeadActivity> listActivities(UUID leadId) {
        return activityRepository.findAllByLeadIdOrderByCreatedAtDesc(leadId);
    }

    @Transactional
    public Lead convertLead(UUID leadId, TrackoraPrincipal actor) {
        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found."));
        if ("CONVERTED".equals(lead.getStatus())) {
            return lead;
        }

        if (lead.getOrganisationId() == null) {
            String baseSlug = lead.getOrganisationName()
                    .toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("^-+|-+$", "");
            if (baseSlug.isBlank()) {
                baseSlug = "org-" + UUID.randomUUID().toString().substring(0, 6);
            }
            String slug = organisationRepository.existsBySlug(baseSlug)
                    ? baseSlug + "-" + UUID.randomUUID().toString().substring(0, 4)
                    : baseSlug;
            Organisation org = organisationRepository.save(new Organisation(lead.getOrganisationName(), slug));
            lead.setOrganisationId(org.getId());
        }

        lead.setStatus("CONVERTED");
        lead.setConvertedAt(Instant.now());
        Lead saved = leadRepository.save(lead);

        activityRepository.save(new LeadActivity(
                leadId,
                actor.userId(),
                actor.email(),
                "CONVERTED",
                "Lead converted to Organisation " + saved.getOrganisationId()
        ));
        auditLogService.record(saved.getOrganisationId(), actor.userId(), actor.email(), "LEAD_CONVERTED", "LEAD", leadId.toString(), "Converted lead " + saved.getLeadCode());
        return saved;
    }

    public String exportCsv(List<Lead> leads) {
        StringBuilder sb = new StringBuilder("leadCode,source,organisationName,fullName,email,phone,planInterest,status,priority,createdAt\n");
        for (Lead l : leads) {
            sb.append(csv(l.getLeadCode())).append(',')
              .append(csv(l.getSource())).append(',')
              .append(csv(l.getOrganisationName())).append(',')
              .append(csv(l.getFullName())).append(',')
              .append(csv(l.getEmail())).append(',')
              .append(csv(l.getPhone())).append(',')
              .append(csv(l.getPlanInterest())).append(',')
              .append(csv(l.getStatus())).append(',')
              .append(csv(l.getPriority())).append(',')
              .append(csv(l.getCreatedAt() != null ? l.getCreatedAt().toString() : ""))
              .append('\n');
        }
        return sb.toString();
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
