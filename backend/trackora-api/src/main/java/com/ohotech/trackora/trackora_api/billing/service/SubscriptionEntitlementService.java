package com.ohotech.trackora.trackora_api.billing.service;

import com.ohotech.trackora.trackora_api.billing.entity.OrganisationSubscription;
import com.ohotech.trackora.trackora_api.billing.entity.SubscriptionPlan;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.common.exception.SubscriptionRequiredException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SubscriptionEntitlementService {

    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository planRepository;

    public SubscriptionEntitlementService(
            OrganisationSubscriptionRepository subscriptionRepository,
            SubscriptionPlanRepository planRepository
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
    }

    public EntitlementSnapshot getEntitlementSnapshot(UUID organisationId) {
        if (organisationId == null) {
            return new EntitlementSnapshot(
                    "NONE", false, false, false, 0, false, 0, 0,
                    null, null, null, null, null,
                    "Organisation context missing."
            );
        }

        Optional<OrganisationSubscription> latestOpt = subscriptionRepository
                .findFirstByOrganisationIdAndStatusInOrderByCreatedAtDesc(
                        organisationId,
                        List.of("ACTIVE", "TRIAL")
                )
                .or(() -> subscriptionRepository.findFirstByOrganisationIdOrderByCreatedAtDesc(organisationId));

        if (latestOpt.isEmpty()) {
            return new EntitlementSnapshot(
                    "NONE", false, false, false, 0, false, 0, 0,
                    null, null, null, null, null,
                    "No active trial or paid subscription found. Please select a plan."
            );
        }

        OrganisationSubscription sub = latestOpt.get();
        SubscriptionPlan plan = planRepository.findById(sub.getPlanId()).orElse(null);
        Instant now = Instant.now();

        String effectiveStatus = sub.getStatus();
        Instant endTimestamp = "TRIAL".equals(effectiveStatus)
                ? (sub.getTrialEndsAt() != null ? sub.getTrialEndsAt() : sub.getExpiresAt())
                : sub.getExpiresAt();
        Instant graceEndsAt = sub.getGraceEndsAt() != null
                ? sub.getGraceEndsAt()
                : SubscriptionDateCalculator.gracePeriodEnd(endTimestamp);

        boolean inGracePeriod = false;
        if (("TRIAL".equals(effectiveStatus) || "ACTIVE".equals(effectiveStatus))
                && endTimestamp != null && !SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(now, endTimestamp)) {
            if (graceEndsAt != null && SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(now, graceEndsAt)) {
                effectiveStatus = "GRACE_READ_ONLY";
                inGracePeriod = true;
            } else {
                effectiveStatus = "EXPIRED";
            }
        } else if ("EXPIRED".equals(effectiveStatus)
                && graceEndsAt != null && SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(now, graceEndsAt)) {
            effectiveStatus = "GRACE_READ_ONLY";
            inGracePeriod = true;
        }

        boolean writeEntitled = "TRIAL".equals(effectiveStatus) || "ACTIVE".equals(effectiveStatus);
        boolean readEntitled = writeEntitled || "GRACE_READ_ONLY".equals(effectiveStatus);
        long daysRemaining = (writeEntitled && endTimestamp != null)
                ? Math.max(0L, Duration.between(now, endTimestamp).toDays())
                : (inGracePeriod && graceEndsAt != null ? Math.max(0L, Duration.between(now, graceEndsAt).toDays()) : 0L);

        String message = switch (effectiveStatus) {
            case "TRIAL" -> "10-day free trial active (" + daysRemaining + " day(s) remaining).";
            case "ACTIVE" -> "Subscription active (" + daysRemaining + " day(s) remaining).";
            case "GRACE_READ_ONLY" -> "Subscription expired. 3-day read-only grace period active until "
                    + graceEndsAt + ". Billing, exports, and read access remain available; renew to resume write operations.";
            case "EXPIRED" -> "Your subscription and 3-day grace period have expired. Billing, invoices, and account recovery remain available; renew to restore workspace access.";
            case "SUSPENDED" -> "Your subscription is suspended. Please contact Trackora support or resolve billing.";
            case "PENDING_PAYMENT" -> "Payment is pending verification. Complete payment to activate your workspace.";
            case "REFUNDED", "CANCELLED" -> "Subscription is inactive (" + effectiveStatus + "). Choose a plan to reactivate.";
            default -> "Subscription status: " + effectiveStatus;
        };

        return new EntitlementSnapshot(
                effectiveStatus,
                writeEntitled,
                readEntitled,
                inGracePeriod,
                daysRemaining,
                plan != null && plan.isAntivirusIncluded(),
                plan != null ? plan.getMaxUsers() : 25,
                plan != null ? plan.getMaxDevices() : 50,
                plan != null ? plan.getCode() : null,
                plan != null ? plan.getName() : null,
                sub.getTrialEndsAt(),
                sub.getExpiresAt(),
                graceEndsAt,
                message
        );
    }

    public EntitlementSnapshot requireActiveEntitlement(UUID organisationId) {
        EntitlementSnapshot snapshot = getEntitlementSnapshot(organisationId);
        if (!snapshot.entitled()) {
            throw new SubscriptionRequiredException(snapshot.message());
        }
        return snapshot;
    }

    public EntitlementSnapshot requireReadEntitlement(UUID organisationId) {
        EntitlementSnapshot snapshot = getEntitlementSnapshot(organisationId);
        if (!snapshot.readEntitled()) {
            throw new SubscriptionRequiredException(snapshot.message());
        }
        return snapshot;
    }

    public void checkUserQuota(UUID organisationId, long currentUsers) {
        EntitlementSnapshot snapshot = requireActiveEntitlement(organisationId);
        if (snapshot.maxUsers() > 0 && currentUsers >= snapshot.maxUsers()) {
            throw new SubscriptionRequiredException(
                    "User seat limit (" + snapshot.maxUsers() + ") reached for your current plan. Upgrade in Billing to add more users."
            );
        }
    }

    public void checkDeviceQuota(UUID organisationId, long currentDevices) {
        EntitlementSnapshot snapshot = requireActiveEntitlement(organisationId);
        if (snapshot.maxDevices() > 0 && currentDevices >= snapshot.maxDevices()) {
            throw new SubscriptionRequiredException(
                    "Managed device limit (" + snapshot.maxDevices() + ") reached for your current plan. Upgrade in Billing to enroll more devices."
            );
        }
    }

    public record EntitlementSnapshot(
            String status,
            boolean entitled,
            boolean readEntitled,
            boolean inGracePeriod,
            long daysRemaining,
            boolean antivirusIncluded,
            int maxUsers,
            int maxDevices,
            String planCode,
            String planName,
            Instant trialEndsAt,
            Instant expiresAt,
            Instant graceEndsAt,
            String message
    ) {
    }
}
