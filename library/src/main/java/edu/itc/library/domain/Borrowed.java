package edu.itc.library.domain;

/** The copy was loaned; carries the created {@link Loan}. */
public record Borrowed(Loan loan) implements BorrowResult {
}