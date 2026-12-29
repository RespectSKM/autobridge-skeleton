package com.autobridge.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Demurrage starts only after the shipping line's free days (FR-27). */
public final class DemurrageCalculator {
    public static final int DEFAULT_FREE_DAYS = 7;

    private DemurrageCalculator() {
    }

    /** Calendar days from the start date to today, inclusive, minus the free days. Never negative. */
    public static long chargeableDays(LocalDate freePeriodStart, LocalDate today, int freeDays) {
        if (freeDays < 0) {
            throw new IllegalArgumentException("Free days cannot be negative");
        }
        long daysUsed = ChronoUnit.DAYS.between(freePeriodStart, today) + 1;
        return Math.max(0, daysUsed - freeDays);
    }

    /** An estimate at a single daily rate. */
    public static BigDecimal estimate(long chargeableDays, BigDecimal dailyRate) {
        return dailyRate.multiply(BigDecimal.valueOf(chargeableDays));
    }
}
