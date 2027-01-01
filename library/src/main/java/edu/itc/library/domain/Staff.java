package edu.itc.library.domain;

import java.util.Objects;

public class Staff extends Member {
    private final String department;

    public Staff(String name, Email email, String department) {
        super(name, email);
        this.department = Objects.requireNonNull(department, "department must not be null");
    }

    public String department() {
        return department;
    }

    @Override
    public int maxLoans() {
        return 10;
    }

    @Override
    public int loanPeriodDays() {
        return 30;
    }
}
