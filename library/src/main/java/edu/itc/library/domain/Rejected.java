package edu.itc.library.domain;

/** The borrow request was refused; carries the reason. */
public record Rejected(String reason) implements BorrowResult {
}