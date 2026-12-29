package com.ohotech.trackora.trackora_api.billing.service;

import java.util.Map;
import java.util.Set;

public final class SubscriptionStateTransitionValidator {

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "TRIAL", Set.of("TRIAL", "ACTIVE", "EXPIRED", "SUSPENDED", "CANCELLED", "PENDING_PAYMENT"),
            "PENDING_PAYMENT", Set.of("ACTIVE", "EXPIRED", "CANCELLED", "TRIAL"),
            "ACTIVE", Set.of("ACTIVE", "PAST_DUE", "EXPIRED", "SUSPENDED", "CANCELLED", "REFUNDED"),
            "PAST_DUE", Set.of("ACTIVE", "EXPIRED", "SUSPENDED", "CANCELLED", "REFUNDED"),
            "EXPIRED", Set.of("ACTIVE", "TRIAL", "CANCELLED"),
            "SUSPENDED", Set.of("ACTIVE", "EXPIRED", "CANCELLED", "REFUNDED"),
            "CANCELLED", Set.of("ACTIVE"),
            "REFUNDED", Set.of("ACTIVE", "CANCELLED")
    );

    private SubscriptionStateTransitionValidator() {
    }

    public static boolean isAllowed(String fromStatus, String toStatus) {
        if (toStatus == null) {
            return false;
        }
        if (fromStatus == null) {
            return true;
        }
        return ALLOWED.getOrDefault(fromStatus, Set.of()).contains(toStatus);
    }

    public static void assertAllowed(String fromStatus, String toStatus) {
        if (!isAllowed(fromStatus, toStatus)) {
            throw new IllegalStateException(
                    "Invalid subscription transition from " + fromStatus + " to " + toStatus
            );
        }
    }
}
