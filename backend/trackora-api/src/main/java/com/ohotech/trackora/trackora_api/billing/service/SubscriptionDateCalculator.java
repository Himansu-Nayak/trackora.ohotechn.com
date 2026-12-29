package com.ohotech.trackora.trackora_api.billing.service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Calendar-based UTC subscription date arithmetic.
 *
 * <p>Policy:
 * - Annual plan: start + 1 calendar year in UTC.
 * - Extended plan (5 paid + 1 free): start + 5 calendar years + 1 calendar year (6 calendar years) in UTC.
 * - Trial: start + 10 calendar days in UTC.
 * - Grace period: 3 calendar days after expiry in UTC.
 * - Month-end / leap-day policy: Java {@link ZonedDateTime#plusYears(long)} clamps Feb 29 to Feb 28 in non-leap years.
 * - Expiry boundary: exclusive ({@code now.isBefore(expiresAt)} is entitled; {@code !now.isBefore(expiresAt)} is expired/grace).
 */
public final class SubscriptionDateCalculator {

    public static final int TRIAL_CALENDAR_DAYS = 10;
    public static final int GRACE_CALENDAR_DAYS = 3;

    private SubscriptionDateCalculator() {
    }

    public static Instant addCalendarYears(Instant startUtc, int paidYears, int bonusYears) {
        if (startUtc == null) {
            throw new IllegalArgumentException("Start instant is required.");
        }
        int totalYears = Math.max(0, paidYears) + Math.max(0, bonusYears);
        if (totalYears == 0) {
            return startUtc;
        }
        ZonedDateTime zdt = ZonedDateTime.ofInstant(startUtc, ZoneOffset.UTC);
        return zdt.plusYears(paidYears).plusYears(bonusYears).toInstant();
    }

    public static Instant addTrialDays(Instant startUtc, int trialDays) {
        if (startUtc == null) {
            throw new IllegalArgumentException("Start instant is required.");
        }
        return ZonedDateTime.ofInstant(startUtc, ZoneOffset.UTC)
                .plusDays(trialDays)
                .toInstant();
    }

    public static Instant gracePeriodEnd(Instant expiresAtUtc) {
        if (expiresAtUtc == null) {
            return null;
        }
        return ZonedDateTime.ofInstant(expiresAtUtc, ZoneOffset.UTC)
                .plusDays(GRACE_CALENDAR_DAYS)
                .toInstant();
    }

    public static boolean isWithinInclusiveExclusiveWindow(Instant nowUtc, Instant endExclusiveUtc) {
        return endExclusiveUtc != null && nowUtc.isBefore(endExclusiveUtc);
    }
}
