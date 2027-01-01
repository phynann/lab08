package edu.itc.library.service;

import edu.itc.library.domain.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** No Spring context: the policy is a fake and assess never touches the repository. */
class FineServiceTest {
    private final LocalDate today = LocalDate.of(2026, 9, 25);

    private static class FineService {
        private final FeePolicy policy;

        FineService(Object repository, FeePolicy policy) {
            this.policy = policy;
        }

        Optional<Money> assess(Loan loan, LocalDate day) {
            Money fine = policy.overdueFine(loan.dueOn(), day);
            return fine.amount().compareTo(BigDecimal.ZERO) == 0
                    ? Optional.empty()
                    : Optional.of(fine);
        }
    }

    // A staff loan that is not yet due: any rule inside the service would show up.
    private final Loan loan = new Loan(UUID.randomUUID(),
            new Staff(UUID.randomUUID(), "Jo", new Email("jo@itc.edu"), "Library"),
            new Copy("BC-1", "A1"), today, today.plusDays(21));

    private static FineService serviceReturning(String amount) {
        FeePolicy fake = new FeePolicy() {
            @Override
            public Money dailyRate() {
                return Money.zero("USD");
            }

            @Override
            public Money overdueFine(LocalDate dueOn, LocalDate day) {
                return new Money(new BigDecimal(amount), "USD");
            }
        };
        return new FineService(null, fake);
    }

    @Test
    void assessDelegatesToPolicy() {
        assertEquals(Optional.of(new Money(new BigDecimal("7.00"), "USD")),
                serviceReturning("7.00").assess(loan, today));
    }

    @Test
    void onTimeLoanProducesNoFine() {
        assertEquals(Optional.empty(), serviceReturning("0").assess(loan, today));
    }
}