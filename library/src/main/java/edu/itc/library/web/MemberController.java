package edu.itc.library.web;

import edu.itc.library.service.LoanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Web layer: member-related endpoints; delegates to the service layer only. */
@RestController
@RequestMapping("/members")
public class MemberController {
    private final LoanService loanService;

    public MemberController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/{memberId}/overdue")
    public List<LoanDto> overdueForMember(UUID memberId, LocalDate today) {
        return loanService.overdueLoans(today).stream()
                .map(l -> new LoanDto(l.id(), l.copy().barcode(), l.dueOn()))
                .toList();
    }
}