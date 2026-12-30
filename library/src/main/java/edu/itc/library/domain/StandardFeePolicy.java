package edu.itc.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Plain {@link FeePolicy}: {@code daysOverdue * dailyRate}, zero when not overdue.
 */
public record StandardFeePolicy(Money dailyRate) implements FeePolicy {
    @Override
    public Money overdueFine(LocalDate dueOn, LocalDate today) {
        if (today == null || !today.isAfter(dueOn)) {
            return Money.zero(dailyRate.currency());
        }
        long daysOverdue = ChronoUnit.DAYS.between(dueOn, today);
        return dailyRate.multipliedBy(daysOverdue);
    }
}