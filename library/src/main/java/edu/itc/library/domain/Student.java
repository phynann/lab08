package edu.itc.library.domain;

import java.util.Objects;

public class Student extends Member {
    private final String studentNo;
    private final String programme;

    public Student(String name, Email email, String studentNo, String programme) {
        super(name, email);
        this.studentNo = Objects.requireNonNull(studentNo, "studentNo must not be null");
        this.programme = Objects.requireNonNull(programme, "programme must not be null");
    }

    public String studentNo() {
        return studentNo;
    }

    public String programme() {
        return programme;
    }

    @Override
    public int maxLoans() {
        return 5;
    }

    @Override
    public int loanPeriodDays() {
        return 14;
    }
}
