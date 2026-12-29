package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.entity.BillingNotificationSent;
import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionAuditLog;
import com.ohotech.trackora.trackora_api.billing.repository.BillingNotificationSentRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
public class TrialAndExpiryScheduler {

    private static final List<Long> TRIAL_REMINDER_DAYS = List.of(7L, 3L, 1L, 0L);
    private static final List<Long> PAID_REMINDER_DAYS = List.of(30L, 15L, 7L, 1L, 0L);

    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final SubscriptionAuditLogRepository auditLogRepository;
    private final BillingNotificationSentRepository notificationSentRepository;
    private final UserRepository userRepository;
    private final EmailDeliveryService emailDeliveryService;
    private final Clock clock;

    @Autowired
    public TrialAndExpiryScheduler(
            OrganisationSubscriptionRepository subscriptionRepository,
            SubscriptionAuditLogRepository auditLogRepository,
            BillingNotificationSentRepository notificationSentRepository,
            UserRepository userRepository,
            EmailDeliveryService emailDeliveryService
    ) {
        this(
                subscriptionRepository,
                auditLogRepository,
                notificationSentRepository,
                userRepository,
                emailDeliveryService,
                Clock.systemUTC()
        );
    }

    public TrialAndExpiryScheduler(
            OrganisationSubscriptionRepository subscriptionRepository,
            SubscriptionAuditLogRepository auditLogRepository,
            BillingNotificationSentRepository notificationSentRepository,
            UserRepository userRepository,
            EmailDeliveryService emailDeliveryService,
            Clock clock
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.auditLogRepository = auditLogRepository;
        this.notificationSentRepository = notificationSentRepository;
        this.userRepository = userRepository;
        this.emailDeliveryService = emailDeliveryService;
        this.clock = clock != null ? clock : Clock.systemUTC();
    }

    @Scheduled(fixedDelayString = "${trackora.billing.expiry-check-ms:300000}")
    @Transactional
    public void processExpirationsAndReminders() {
        Instant now = Instant.now(clock);

        for (OrganisationSubscription sub : subscriptionRepository.findAllByStatusIn(List.of("TRIAL", "ACTIVE"))) {
            Instant endAt = "TRIAL".equals(sub.getStatus())
                    ? (sub.getTrialEndsAt() != null ? sub.getTrialEndsAt() : sub.getExpiresAt())
                    : sub.getExpiresAt();
            if (endAt == null) {
                continue;
            }

            if (!SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(now, endAt)) {
                String prev = sub.getStatus();
                if (sub.getGraceEndsAt() == null) {
                    sub.setGraceEndsAt(SubscriptionDateCalculator.gracePeriodEnd(endAt));
                }
                sub.setStatus("EXPIRED");
                subscriptionRepository.save(sub);
                auditLogRepository.save(new SubscriptionAuditLog(
                        sub.getOrganisationId(),
                        sub.getId(),
                        prev,
                        "EXPIRED",
                        null,
                        "system-scheduler",
                        "Subscription validity ended at " + endAt + "; 3-day read-only grace until " + sub.getGraceEndsAt()
                ));
                sendIdempotentAlert(
                        sub,
                        "TRIAL".equals(prev) ? "TRIAL_EXPIRED" : "SUBSCRIPTION_EXPIRED",
                        0L,
                        "TRACKORA — Subscription Expired (3-Day Read-Only Grace Active)",
                        "Your Trackora " + ("TRIAL".equals(prev) ? "free trial" : "subscription")
                                + " has expired. A 3-day read-only grace period is active until " + sub.getGraceEndsAt()
                                + ". Your data is safely preserved; renew in Billing to resume write operations."
                );
                continue;
            }

            long daysLeft = Duration.between(now, endAt).toDays();
            List<Long> thresholds = "TRIAL".equals(sub.getStatus()) ? TRIAL_REMINDER_DAYS : PAID_REMINDER_DAYS;
            if (thresholds.contains(daysLeft)) {
                String type = "TRIAL".equals(sub.getStatus()) ? "TRIAL_REMINDER" : "EXPIRY_REMINDER";
                sendIdempotentAlert(
                        sub,
                        type,
                        daysLeft,
                        "TRACKORA — " + daysLeft + " Day(s) Remaining on Your "
                                + ("TRIAL".equals(sub.getStatus()) ? "Free Trial" : "Subscription"),
                        "Your Trackora " + ("TRIAL".equals(sub.getStatus()) ? "10-day free trial" : "paid subscription")
                                + " expires in " + daysLeft + " day(s) (" + endAt + "). Visit Billing to choose or renew your plan."
                );
            }
        }
    }

    private void sendIdempotentAlert(
            OrganisationSubscription sub,
            String type,
            long daysLeft,
            String subject,
            String body
    ) {
        String key = sub.getId() + ":" + type + ":" + daysLeft;
        if (notificationSentRepository.existsByNotificationKey(key)) {
            return;
        }
        notificationSentRepository.save(new BillingNotificationSent(
                sub.getOrganisationId(),
                sub.getId(),
                key,
                type
        ));
        for (User user : userRepository.findAllByOrganisationId(sub.getOrganisationId())) {
            try {
                emailDeliveryService.sendNotificationEmail(user.getEmail(), subject, body, type);
            } catch (RuntimeException ignored) {
                // Notification failure must never abort scheduler state transitions.
            }
        }
    }
}
