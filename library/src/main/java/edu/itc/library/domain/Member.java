package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A library member. Abstract root of a {@link InheritanceType#JOINED} hierarchy:
 * {@link Student} and {@link Staff} are stored in their own joined tables.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Member {
    @Id
    private UUID id;
    private String name;
    @Embedded
    private Email email;

    // Member "1" --> "0..*" Loan : activeLoans  (navigable from Member)
    @OneToMany(mappedBy = "member")
    private List<Loan> loans = new ArrayList<>();

    protected Member() {                       // JPA only
    }

    protected Member(UUID id, String name, Email email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public UUID id() { return id; }

    public String name() { return name; }

    public Email email() { return email; }

    /** Maximum number of concurrent loans, decided by the concrete subtype. */
    public abstract int maxLoans();

    /** Loan period in days, decided by the concrete subtype. */
    public abstract int loanPeriodDays();

    /** Whether this member is excused from overdue fines. */
    public boolean isFineExempt() { return false; }

    /** Currently outstanding loans (not yet returned). */
    public List<Loan> activeLoans() {
        return loans.stream().filter(l -> l.returnedOn() == null).toList();
    }

    public BorrowResult borrow(Copy copy, LocalDate today) {
        if (activeLoans().size() >= maxLoans()) {
            return new Rejected("loan limit %d reached".formatted(maxLoans()));
        }
        if (copy.status() != CopyStatus.AVAILABLE) {
            return new Rejected("copy not available");
        }
        Loan loan = new Loan(UUID.randomUUID(), this, copy, today,
                today.plusDays(loanPeriodDays()));
        copy.markOnLoan();
        loans.add(loan);
        return new Borrowed(loan);
    }

}