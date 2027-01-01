package edu.itc.library.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FeePolicyTest {
    private static final LocalDate BORROWED_ON = LocalDate.of(2026, 3, 1);
    private static final LocalDate DUE_ON = LocalDate.of(2026, 3, 15);

    private final FeePolicy dailyPolicy = new DailyFeePolicy();
    private final FeePolicy flatPolicy = new FlatFeePolicy();

    @Test
    void threeDaysLateCosts150WithDailyPolicy() {
        Loan loan = new Loan("L-1", BORROWED_ON, DUE_ON);
        Money fee = dailyPolicy.compute(loan, DUE_ON.plusDays(3));
        assertEquals(Money.of("1.50"), fee);
    }

    @Test
    void threeDaysLateCosts500WithFlatPolicy() {
        Loan loan = new Loan("L-2", BORROWED_ON, DUE_ON);
        Money fee = flatPolicy.compute(loan, DUE_ON.plusDays(3));
        assertEquals(Money.of("5.00"), fee);
    }

    @Test
    void hundredDaysLateIsCappedAt2000WithDailyPolicy() {
        Loan loan = new Loan("L-3", BORROWED_ON, DUE_ON);
        Money fee = dailyPolicy.compute(loan, DUE_ON.plusDays(100));
        assertEquals(Money.of("20.00"), fee);
    }

    @Test
    void loanReturnedOnTimeCostsZeroWithBothPolicies() {
        Loan loan = new Loan("L-4", BORROWED_ON, DUE_ON, DUE_ON);
        LocalDate afterDueDate = DUE_ON.plusDays(5);
        assertEquals(Money.ZERO, dailyPolicy.compute(loan, afterDueDate));
        assertEquals(Money.ZERO, flatPolicy.compute(loan, afterDueDate));
    }
}
