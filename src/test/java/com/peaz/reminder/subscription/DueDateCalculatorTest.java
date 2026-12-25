package com.peaz.reminder.subscription;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DueDateCalculatorTest {

    @Test
    void monthlyMovesToSameDayNextMonth() {
        assertEquals(LocalDate.of(2027, 2, 5),
                DueDateCalculator.next(LocalDate.of(2027, 1, 5), BillingCycle.MONTHLY, 5));
    }

    @Test
    void monthlyClampsToEndOfShortMonth() {
        assertEquals(LocalDate.of(2027, 2, 28),
                DueDateCalculator.next(LocalDate.of(2027, 1, 31), BillingCycle.MONTHLY, 31));
    }

    @Test
    void monthlyReturnsToOriginalDayAfterShortMonth() {
        assertEquals(LocalDate.of(2027, 3, 31),
                DueDateCalculator.next(LocalDate.of(2027, 2, 28), BillingCycle.MONTHLY, 31));
    }

    @Test
    void monthlyUsesLeapDayInLeapYear() {
        assertEquals(LocalDate.of(2028, 2, 29),
                DueDateCalculator.next(LocalDate.of(2028, 1, 31), BillingCycle.MONTHLY, 31));
    }

    @Test
    void monthlyRollsOverTheYear() {
        assertEquals(LocalDate.of(2028, 1, 15),
                DueDateCalculator.next(LocalDate.of(2027, 12, 15), BillingCycle.MONTHLY, 15));
    }

    @Test
    void weeklyAddsSevenDays() {
        assertEquals(LocalDate.of(2027, 1, 12),
                DueDateCalculator.next(LocalDate.of(2027, 1, 5), BillingCycle.WEEKLY, 5));
    }

    @Test
    void quarterlyAddsThreeMonths() {
        assertEquals(LocalDate.of(2027, 4, 5),
                DueDateCalculator.next(LocalDate.of(2027, 1, 5), BillingCycle.QUARTERLY, 5));
    }

    @Test
    void quarterlyClampsToEndOfFebruary() {
        assertEquals(LocalDate.of(2027, 2, 28),
                DueDateCalculator.next(LocalDate.of(2026, 11, 30), BillingCycle.QUARTERLY, 30));
    }

    @Test
    void yearlyLeapDayFallsBackThenReturns() {
        LocalDate first = DueDateCalculator.next(LocalDate.of(2028, 2, 29), BillingCycle.YEARLY, 29);
        assertEquals(LocalDate.of(2029, 2, 28), first);
        LocalDate second = DueDateCalculator.next(first, BillingCycle.YEARLY, 29);
        assertEquals(LocalDate.of(2030, 2, 28), second);
        LocalDate fourthYear = DueDateCalculator.next(LocalDate.of(2031, 2, 28), BillingCycle.YEARLY, 29);
        assertEquals(LocalDate.of(2032, 2, 29), fourthYear);
    }
}