package edu.itc.library.service;

import edu.itc.library.domain.BorrowResult;
import edu.itc.library.domain.Borrowed;
import edu.itc.library.domain.Copy;
import edu.itc.library.domain.CopyRepository;
import edu.itc.library.domain.Loan;
import edu.itc.library.domain.LoanRepository;
import edu.itc.library.domain.Member;
import edu.itc.library.domain.MemberRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Use case: borrowing copies. Depends on domain ports only. */
@Service
public class LoanService {
    private final LoanRepository loans;
    private final MemberRepository members;
    private final CopyRepository copies;

    public LoanService(LoanRepository loans, MemberRepository members, CopyRepository copies) {
        this.loans = loans;
        this.members = members;
        this.copies = copies;
    }

    public BorrowResult borrow(UUID memberId, String barcode, LocalDate today) {
        Member member = members.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("unknown member: " + memberId));
        Copy copy = copies.findByBarcode(barcode)
                .orElseThrow(() -> new IllegalArgumentException("unknown copy: " + barcode));
        BorrowResult result = member.borrow(copy, today);
        if (result instanceof Borrowed b) {
            loans.save(b.loan());
        }
        return result;
    }

    public List<Loan> overdueLoans(LocalDate today) {
        return loans.findOverdue(today);
    }
}