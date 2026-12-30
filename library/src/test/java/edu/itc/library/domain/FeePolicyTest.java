package edu.itc.library.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Plain JUnit test of the {@link FeePolicy} port through {@link StandardFeePolicy}. */
class FeePolicyTest {
    private final FeePolicy policy = new StandardFeePolicy(new Money(BigDecimal.ONE, "USD"));
    private final LocalDate dueOn = LocalDate.of(2026, 9, 25);

    @Test
    void noFineWhenLoanIsNotOverdue() {
        Money fine = policy.overdueFine(dueOn, LocalDate.of(2026, 9, 24));
        assertEquals(Money.zero("USD"), fine);
    }

    @Test
    void noFineWhenDueToday() {
        Money fine = policy.overdueFine(dueOn, dueOn);
        assertEquals(Money.zero("USD"), fine);
    }

    @Test
    void oneDayOverdueChargesOneDailyRate() {
        Money fine = policy.overdueFine(dueOn, LocalDate.of(2026, 9, 26));
        assertEquals(new Money(BigDecimal.ONE, "USD"), fine);
    }

    @Test
    void fineGrowsLinearlyWithOverdueDays() {
        Money fine = policy.overdueFine(dueOn, LocalDate.of(2026, 9, 30));
        assertEquals(new Money(BigDecimal.valueOf(5), "USD"), fine);
    }
}