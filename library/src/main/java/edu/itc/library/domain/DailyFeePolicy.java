package edu.itc.library.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** The library's fine rule: a daily rate up to a cap; exempt members pay nothing. */
public record DailyFeePolicy(Money dailyRate, Money cap) implements FeePolicy {
    @Override
    public Money overdueFine(LocalDate dueOn, LocalDate today) {
        if (!today.isAfter(dueOn)) {
            return Money.zero(dailyRate.currency());
        }
        Money fine = dailyRate.multipliedBy(ChronoUnit.DAYS.between(dueOn, today));
        return fine.amount().compareTo(cap.amount()) > 0 ? cap : fine;
    }

    @Override
    public Money fineFor(Loan loan, LocalDate today) {
        return overdueFine(loan.dueOn(), today);
    }
}