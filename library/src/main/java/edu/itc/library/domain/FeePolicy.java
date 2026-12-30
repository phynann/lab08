package edu.itc.library.domain;

import java.time.LocalDate;

/** Port: pricing overdue loans. Implemented by domain/service policy objects. */
public interface FeePolicy {
    Money dailyRate();

    Money overdueFine(LocalDate dueOn, LocalDate today);
}