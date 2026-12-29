package com.autobridge.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DemurrageCalculatorTest {
    private final LocalDate start = LocalDate.of(2026, 12, 1);

    private long daysOn(int dayOfMonth) {
        return DemurrageCalculator.chargeableDays(start, LocalDate.of(2026, 12, dayOfMonth),
                DemurrageCalculator.DEFAULT_FREE_DAYS);
    }

    @Test
    void chargesNothingUpToTheLastFreeDay() {
        assertEquals(0, daysOn(1));
        assertEquals(0, daysOn(7));
    }

    @Test
    void startsChargingOnTheDayAfterTheFreeDays() {
        assertEquals(1, daysOn(8));
        assertEquals(13, daysOn(20));
    }

    @Test
    void multipliesChargeableDaysByTheRate() {
        assertEquals(new BigDecimal("6500.00"), DemurrageCalculator.estimate(13, new BigDecimal("500.00")));
    }

    @Test
    void refusesNegativeFreeDays() {
        assertThrows(IllegalArgumentException.class,
                () -> DemurrageCalculator.chargeableDays(start, start, -1));
    }
}
