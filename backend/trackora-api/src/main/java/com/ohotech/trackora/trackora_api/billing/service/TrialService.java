package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.entity.TrialHistory;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class TrialService {

    public static final int DEFAULT_TRIAL_DAYS = 10;

    private final TrialHistoryRepository trialHistoryRepository;
    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionAuditLogRepository subscriptionAuditLogRepository;
    private final AuditLogService auditLogService;
    private final EmailDeliveryService emailDeliveryService;
    private final UserRepository userRepository;

    public TrialService(
            TrialHistoryRepository trialHistoryRepository,
            OrganisationSubscriptionRepository subscriptionRepository,
            SubscriptionPlanRepository planRepository,
            SubscriptionAuditLogRepository subscriptionAuditLogRepository,
            AuditLogService auditLogService,
            EmailDeliveryService emailDeliveryService,
            UserRepository userRepository
    ) {
        this.trialHistoryRepository = trialHistoryRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.subscriptionAuditLogRepository = subscriptionAuditLogRepository;
        this.auditLogService = auditLogService;
        this.emailDeliveryService = emailDeliveryService;
        this.userRepository = userRepository;
    }

    @Transactional
    public Optional<OrganisationSubscription> startTrialOnApproval(
            Organisation org,
            String adminEmail,
            TrackoraPrincipal actor
    ) {
        String normalizedEmail = adminEmail != null ? adminEmail.trim().toLowerCase(Locale.ROOT) : "";
        String normalizedOrgName = org.getName() != null ? org.getName().trim().toLowerCase(Locale.ROOT) : "";

        if (trialHistoryRepository.existsByOrganisationId(org.getId())
                || (!normalizedEmail.isBlank() && trialHistoryRepository.existsByNormalizedEmailIgnoreCase(normalizedEmail))
                || (!normalizedOrgName.isBlank() && trialHistoryRepository.existsByNormalizedOrgNameIgnoreCase(normalizedOrgName))) {
            auditLogService.record(
                    org.getId(),
                    actor != null ? actor.userId() : null,
                    actor != null ? actor.email() : "system",
                    "TRIAL_SKIPPED_DUPLICATE",
                    "SUBSCRIPTION",
                    org.getId().toString(),
                    "Organisation or email already consumed a free trial."
            );
            return Optional.empty();
        }

        boolean alreadyHasActivePaid = subscriptionRepository
                .findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(org.getId(), List.of("ACTIVE", "TRIAL"))
                .isPresent();
        if (alreadyHasActivePaid) {
            return Optional.empty();
        }

        SubscriptionPlan trialPlan = planRepository.findByCode("TRIAL_10D")
                .or(() -> planRepository.findByCode("PLAN_1Y"))
                .orElse(null);
        if (trialPlan == null) {
            return Optional.empty();
        }

        Instant now = Instant.now();
        Instant trialEndsAt = SubscriptionDateCalculator.addTrialDays(now, DEFAULT_TRIAL_DAYS);

        OrganisationSubscription sub = new OrganisationSubscription(org.getId(), trialPlan.getId());
        sub.setStatus("TRIAL");
        sub.setStartsAt(now);
        sub.setTrialStartsAt(now);
        sub.setTrialEndsAt(trialEndsAt);
        sub.setExpiresAt(trialEndsAt);
        sub.setGraceEndsAt(SubscriptionDateCalculator.gracePeriodEnd(trialEndsAt));
        sub = subscriptionRepository.save(sub);

        TrialHistory history = new TrialHistory(
                org.getId(),
                normalizedEmail,
                normalizedOrgName,
                now,
                trialEndsAt
        );
        trialHistoryRepository.save(history);

        subscriptionAuditLogRepository.save(new SubscriptionAuditLog(
                org.getId(),
                sub.getId(),
                null,
                "TRIAL",
                actor != null ? actor.userId() : null,
                actor != null ? actor.email() : "system",
                "10-day free trial automatically started on organisation approval."
        ));

        if (!normalizedEmail.isBlank()) {
            emailDeliveryService.sendNotificationEmail(
                    normalizedEmail,
                    "TRACKORA — Your 10-Day Enterprise Free Trial Is Active",
                    "Your organisation (" + org.getName() + ") has been approved and your 10-day free trial is now active until "
                            + trialEndsAt + ". Full Trackora modules and in-built antivirus protection are enabled.",
                    "TRIAL_STARTED"
            );
        }

        return Optional.of(sub);
    }

    @Transactional
    public TrialHistory extendTrial(
            UUID organisationId,
            int extraDays,
            String reason,
            TrackoraPrincipal admin
    ) {
        if (extraDays < 1 || extraDays > 30) {
            throw new IllegalArgumentException("Trial extension must be between 1 and 30 days.");
        }
        String safeReason = (reason == null || reason.isBlank())
                ? "Platform administrator granted trial extension"
                : reason.trim();

        TrialHistory history = trialHistoryRepository.findByOrganisationId(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Trial history not found for organisation."));

        Instant base = history.getTrialEndsAt().isAfter(Instant.now()) ? history.getTrialEndsAt() : Instant.now();
        Instant newEnd = base.plus(extraDays, ChronoUnit.DAYS);

        history.setTrialEndsAt(newEnd);
        history.setExtendedDays(history.getExtendedDays() + extraDays);
        history.setExtendedBy(admin.userId());
        history.setExtensionReason(safeReason);
        history.setStatus("ACTIVE");
        trialHistoryRepository.save(history);

        OrganisationSubscription sub = subscriptionRepository
                .findFirstByOrganisationIdOrderByCreatedAtDesc(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found for organisation."));

        String prevStatus = sub.getStatus();
        if ("EXPIRED".equals(prevStatus) || "TRIAL".equals(prevStatus)) {
            SubscriptionStateTransitionValidator.assertAllowed(prevStatus, "TRIAL");
            sub.setStatus("TRIAL");
            sub.setTrialEndsAt(newEnd);
            sub.setExpiresAt(newEnd);
            sub.setGraceEndsAt(SubscriptionDateCalculator.gracePeriodEnd(newEnd));
            subscriptionRepository.save(sub);
        }

        subscriptionAuditLogRepository.save(new SubscriptionAuditLog(
                organisationId,
                sub.getId(),
                prevStatus,
                sub.getStatus(),
                admin.userId(),
                admin.email(),
                "Trial extended by " + extraDays + " days. Reason: " + safeReason
        ));

        auditLogService.record(
                organisationId,
                admin.userId(),
                admin.email(),
                "TRIAL_EXTENDED",
                "SUBSCRIPTION",
                sub.getId() != null ? sub.getId().toString() : organisationId.toString(),
                "Extended trial by " + extraDays + " days until " + newEnd + " | Reason: " + safeReason
        );

        for (User u : userRepository.findAllByOrganisationId(organisationId)) {
            emailDeliveryService.sendNotificationEmail(
                    u.getEmail(),
                    "TRACKORA — Your Free Trial Has Been Extended",
                    "Your Trackora free trial has been extended by " + extraDays + " day(s) until " + newEnd + ".",
                    "TRIAL_EXTENDED"
            );
        }

        return history;
    }
}
