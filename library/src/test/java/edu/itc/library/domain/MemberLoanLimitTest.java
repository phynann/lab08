package edu.itc.library.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Loan-limit rule: plain JUnit, no Spring context. Assertions use switch
 * pattern matching over the sealed {@link BorrowResult}.
 */
class MemberLoanLimitTest {
    private final LocalDate today = LocalDate.of(2026, 9, 25);

    @Test
    void studentCannotExceedFiveLoans() {
        Member ann = new Student(UUID.randomUUID(), "Ann",
                new Email("ann@itc.edu"), "S-1001");
        Book book = new Book("978-0134685991", "Effective Java");
        for (int i = 0; i < 5; i++) {
            BorrowResult result = ann.borrow(book.addCopy("BC-" + i, "A1"), today);
            switch (result) {
                case Borrowed b -> assertTrue(b.loan().dueOn().isAfter(today));
                case Rejected r -> fail("loan " + (i + 1) + " should be granted: " + r.reason());
            }
        }
        BorrowResult sixth = ann.borrow(book.addCopy("BC-6", "A1"), today);
        switch (sixth) {
            case Rejected r -> assertEquals("loan limit 5 reached", r.reason());
            case Borrowed b -> fail("sixth loan must be rejected");
        }
    }

    @Test
    void staffMayHoldTenLoans() {
        Member jo = new Staff(UUID.randomUUID(), "Jo",
                new Email("jo@itc.edu"), "Library");
        Book book = new Book("978-0134013637", "Clean Code");
        for (int i = 0; i < 10; i++) {
            BorrowResult result = jo.borrow(book.addCopy("BC-" + i, "B2"), today);
            switch (result) {
                case Borrowed b -> assertTrue(b.loan().dueOn().isAfter(today));
                case Rejected r -> fail("staff loan " + (i + 1) + " rejected: " + r.reason());
            }
        }
        BorrowResult eleventh = jo.borrow(book.addCopy("BC-10", "B2"), today);
        switch (eleventh) {
            case Rejected r -> assertEquals("loan limit 10 reached", r.reason());
            case Borrowed b -> fail("eleventh staff loan must be rejected");
        }
    }

    @Test
    void studentDueDateIsFourteenDays() {
        Member ann = new Student(UUID.randomUUID(), "Ann",
                new Email("ann@itc.edu"), "S-1001");
        Book book = new Book("978-0134685991", "Effective Java");
        BorrowResult result = ann.borrow(book.addCopy("BC-1", "A1"), today);
        switch (result) {
            case Borrowed b -> assertEquals(today.plusDays(14), b.loan().dueOn());
            case Rejected r -> fail("loan rejected: " + r.reason());
        }
    }

    @Test
    void copyOnLoanIsRejected() {
        Member ann = new Student(UUID.randomUUID(), "Ann",
                new Email("ann@itc.edu"), "S-1001");
        Member bob = new Student(UUID.randomUUID(), "Bob",
                new Email("bob@itc.edu"), "S-1002");
        Book book = new Book("978-0134685991", "Effective Java");
        Copy copy = book.addCopy("BC-1", "A1");

        BorrowResult first = ann.borrow(copy, today);
        switch (first) {
            case Borrowed b -> assertEquals(today.plusDays(14), b.loan().dueOn());
            case Rejected r -> fail("first borrow rejected: " + r.reason());
        }
        // the copy is now ON_LOAN: rejected for the same member ...
        BorrowResult again = ann.borrow(copy, today);
        switch (again) {
            case Rejected r -> assertEquals("copy not available", r.reason());
            case Borrowed b -> fail("same copy must not be re-loaned");
        }
        // ... and for anyone else
        BorrowResult byBob = bob.borrow(copy, today);
        switch (byBob) {
            case Rejected r -> assertEquals("copy not available", r.reason());
            case Borrowed b -> fail("another member must not borrow an on-loan copy");
        }
    }
}