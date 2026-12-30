package edu.itc.library.repository;

import edu.itc.library.domain.Loan;
import edu.itc.library.domain.LoanRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Spring Data adapter realizing the {@link LoanRepository} port. */
@Repository
public interface JpaLoanRepository extends JpaRepository<Loan, UUID>, LoanRepository {
    @Query("select l from Loan l where l.dueOn < ?1 and l.returnedOn is null")
    List<Loan> findOverdue(LocalDate today);
}