package edu.itc.library.service;

import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.LoanRepository;
import edu.itc.library.domain.Money;

import java.time.LocalDate;

/** Use case: computing overdue fines. Depends on domain ports only. */
public class FineService {
    private final LoanRepository loans;
    private final FeePolicy policy;

    public FineService(LoanRepository loans, FeePolicy policy) {
        this.loans = loans;
        this.policy = policy;
    }

    public Money totalOverdueFines(LocalDate today) {
        Money total = Money.zero(policy.dailyRate().currency());
        for (Loan loan : loans.findOverdue(today)) {
            total = total.add(policy.overdueFine(loan.dueOn(), today));
        }
        return total;
    }
}