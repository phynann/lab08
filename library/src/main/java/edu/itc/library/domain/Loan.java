package edu.itc.library.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * A lending of one {@link Copy} to one {@link Member} (multiplicity 1 on both ends).
 */
@Entity
public class Loan {
    @Id
    private UUID id;
    @ManyToOne(optional = false)
    private Member member;
    @ManyToOne(optional = false)
    private Copy copy;
    private LocalDate borrowedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;              // null while the copy is out

    protected Loan() {                         // JPA only
    }

    public Loan(UUID id, Member member, Copy copy, LocalDate borrowedOn, LocalDate dueOn) {
        this.id = id;
        this.member = member;
        this.copy = copy;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    public UUID id() { return id; }

    public Member member() { return member; }

    public Copy copy() { return copy; }

    public LocalDate borrowedOn() { return borrowedOn; }

    public LocalDate dueOn() { return dueOn; }

    /** Null while the copy is out, set when the copy is returned. */
    public LocalDate returnedOn() { return returnedOn; }

    public void returnOn(LocalDate date) {
        this.returnedOn = date;
        copy.markAvailable();
    }
}