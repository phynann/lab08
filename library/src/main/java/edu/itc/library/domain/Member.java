package edu.itc.library.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Member {
    private final String name;
    private final Email email;
    private final List<Loan> activeLoans = new ArrayList<>();

    protected Member(String name, Email email) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public abstract int maxLoans();          // Student 5, Staff 10

    public abstract int loanPeriodDays();    // Student 14, Staff 30

    public boolean canBorrow() {
        return activeLoans.size() < maxLoans();
    }

    public List<Loan> activeLoans() {
        return List.copyOf(activeLoans);
    }
}
