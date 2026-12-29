package com.ohotech.trackora.trackora_api.organisation.service;

import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;

import java.util.Map;
import java.util.Set;

public final class OrganisationStateTransitionValidator {

    private static final Map<OrganisationStatus, Set<OrganisationStatus>> ALLOWED = Map.of(
            OrganisationStatus.PENDING_VERIFICATION, Set.of(OrganisationStatus.PENDING_APPROVAL, OrganisationStatus.REJECTED),
            OrganisationStatus.PENDING_APPROVAL, Set.of(OrganisationStatus.ACTIVE, OrganisationStatus.REJECTED, OrganisationStatus.SUSPENDED),
            OrganisationStatus.ACTIVE, Set.of(OrganisationStatus.SUSPENDED, OrganisationStatus.ARCHIVED),
            OrganisationStatus.SUSPENDED, Set.of(OrganisationStatus.ACTIVE, OrganisationStatus.ARCHIVED),
            OrganisationStatus.REJECTED, Set.of(OrganisationStatus.PENDING_APPROVAL, OrganisationStatus.ARCHIVED),
            OrganisationStatus.ARCHIVED, Set.of()
    );

    private OrganisationStateTransitionValidator() {
    }

    public static boolean isAllowed(OrganisationStatus from, OrganisationStatus to) {
        if (from == null || to == null) {
            return false;
        }
        return ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }

    public static void assertAllowed(OrganisationStatus from, OrganisationStatus to) {
        if (!isAllowed(from, to)) {
            throw new IllegalStateException(
                    "Invalid organisation status transition from " + from + " to " + to
            );
        }
    }
}
