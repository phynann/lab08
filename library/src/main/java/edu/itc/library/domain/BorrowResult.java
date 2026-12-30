package edu.itc.library.domain;

/**
 * Result of {@link Member#borrow(Copy, LocalDate)}.
 * A loan is either granted ({@link Borrowed}) or rejected ({@link Rejected}).
 */
public sealed interface BorrowResult permits Borrowed, Rejected {
}