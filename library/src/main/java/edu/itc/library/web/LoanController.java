package edu.itc.library.web;

import edu.itc.library.domain.BorrowResult;
import edu.itc.library.domain.Borrowed;
import edu.itc.library.domain.Rejected;
import edu.itc.library.service.LoanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Web layer: delegates to the service layer; knows nothing of repositories or infrastructure. */
@RestController
@RequestMapping("/loans")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/borrow")
    public String borrow(UUID memberId, String copyBarcode, LocalDate today) {
        return switch (loanService.borrow(memberId, copyBarcode, today)) {
            case Borrowed b -> "loaned " + b.loan().id() + ", due " + b.loan().dueOn();
            case Rejected r -> "rejected: " + r.reason();
        };
    }

    @GetMapping("/overdue")
    public List<LoanDto> overdue(LocalDate today) {
        return loanService.overdueLoans(today).stream()
                .map(l -> new LoanDto(l.id(), l.copy().barcode(), l.dueOn()))
                .toList();
    }
}