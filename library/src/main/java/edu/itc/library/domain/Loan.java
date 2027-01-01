package edu.itc.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Loan {
    private final String loanId;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private LocalDate returnedOn;

    public Loan(String loanId, LocalDate borrowedOn, LocalDate dueOn) {
        this(loanId, borrowedOn, dueOn, null);
    }

    public Loan(String loanId, LocalDate borrowedOn, LocalDate dueOn, LocalDate returnedOn) {
        this.loanId = Objects.requireNonNull(loanId, "loanId must not be null");
        this.borrowedOn = Objects.requireNonNull(borrowedOn, "borrowedOn must not be null");
        this.dueOn = Objects.requireNonNull(dueOn, "dueOn must not be null");
        this.returnedOn = returnedOn;
    }

    public String loanId() {
        return loanId;
    }

    public LocalDate borrowedOn() {
        return borrowedOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    public LocalDate returnedOn() {
        return returnedOn;
    }

    public void markReturned(LocalDate returnedOn) {
        this.returnedOn = Objects.requireNonNull(returnedOn, "returnedOn must not be null");
    }

    public boolean isOverdue(LocalDate today) {
        return daysLate(today) > 0;
    }

    public long daysLate(LocalDate today) {
        LocalDate effectiveDate = returnedOn != null ? returnedOn : today;
        long days = ChronoUnit.DAYS.between(dueOn, effectiveDate);
        return Math.max(0L, days);
    }
}
