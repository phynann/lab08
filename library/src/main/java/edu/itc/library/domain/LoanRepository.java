package edu.itc.library.domain;

import java.time.LocalDate;
import java.util.List;

/** Port: persistence access for loans. Implemented by Spring Data adapters. */
public interface LoanRepository {
    Loan save(Loan loan);

    List<Loan> findOverdue(LocalDate today);
}