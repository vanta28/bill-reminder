package com.peaz.reminder.subscription;

import java.time.LocalDate;
import java.time.YearMonth;

public final class DueDateCalculator {

    private DueDateCalculator() {
    }

    public static LocalDate next(LocalDate current, BillingCycle cycle, int anchorDay) {
        if (cycle == BillingCycle.WEEKLY) {
            return current.plusWeeks(1);
        }
        int months = switch (cycle) {
            case MONTHLY -> 1;
            case QUARTERLY -> 3;
            case YEARLY -> 12;
            default -> throw new IllegalArgumentException("Unexpected cycle: " + cycle);
        };
        YearMonth target = YearMonth.from(current).plusMonths(months);
        int day = Math.min(anchorDay, target.lengthOfMonth());
        return target.atDay(day);
    }
}