package edu.itc.library.domain;

import java.time.LocalDate;

/** Port: pricing overdue loans. Implemented by domain/service policy objects. */
public interface FeePolicy {
    Money dailyRate();

    Money overdueFine(LocalDate dueOn, LocalDate today);

    /** Fine for one loan. A policy may override this to look at the borrower. */
    default Money fineFor(Loan loan, LocalDate today) {
        return overdueFine(loan.dueOn(), today);
    }
}