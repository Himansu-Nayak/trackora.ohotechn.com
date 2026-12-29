package com.ohotech.trackora.trackora_api.billing.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubscriptionDateCalculatorTest {

    @Test
    void shouldAddOneCalendarYearForNormalAndLeapYears() {
        Instant normalStart = ZonedDateTime.of(2025, 3, 15, 10, 30, 0, 0, ZoneOffset.UTC).toInstant();
        Instant normalEnd = SubscriptionDateCalculator.addCalendarYears(normalStart, 1, 0);
        assertEquals(ZonedDateTime.of(2026, 3, 15, 10, 30, 0, 0, ZoneOffset.UTC).toInstant(), normalEnd);

        // Leap year spanning Feb 29, 2024 -> Feb 28, 2025
        Instant leapDay = ZonedDateTime.of(2024, 2, 29, 12, 0, 0, 0, ZoneOffset.UTC).toInstant();
        Instant afterOneYear = SubscriptionDateCalculator.addCalendarYears(leapDay, 1, 0);
        assertEquals(ZonedDateTime.of(2025, 2, 28, 12, 0, 0, 0, ZoneOffset.UTC).toInstant(), afterOneYear);
    }

    @Test
    void shouldAddFivePlusOneCalendarYearsForExtendedPlan() {
        Instant start = ZonedDateTime.of(2026, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant();
        Instant end = SubscriptionDateCalculator.addCalendarYears(start, 5, 1);
        assertEquals(ZonedDateTime.of(2032, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant(), end);
    }

    @Test
    void shouldHandleMonthEndAndTimezoneConversionConsistentlyInUtc() {
        // 2026-01-31 18:30 UTC (which is 2026-02-01 00:00 IST)
        Instant istMidnight = ZonedDateTime.of(2026, 2, 1, 0, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30)).toInstant();
        Instant end = SubscriptionDateCalculator.addCalendarYears(istMidnight, 1, 0);
        assertEquals(ZonedDateTime.of(2027, 1, 31, 18, 30, 0, 0, ZoneOffset.UTC).toInstant(), end);
    }

    @Test
    void shouldEnforceExclusiveExpiryBoundaryAndThreeDayGrace() {
        Instant end = ZonedDateTime.of(2026, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();
        assertTrue(SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(end.minusSeconds(1), end));
        assertFalse(SubscriptionDateCalculator.isWithinInclusiveExclusiveWindow(end, end));

        Instant graceEnd = SubscriptionDateCalculator.gracePeriodEnd(end);
        assertEquals(ZonedDateTime.of(2026, 6, 4, 0, 0, 0, 0, ZoneOffset.UTC).toInstant(), graceEnd);
    }
}
