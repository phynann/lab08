package edu.itc.library.web;

import java.time.LocalDate;
import java.util.UUID;

/** DTO: a loan transferred to the web layer. */
public record LoanDto(UUID id, String copyBarcode, LocalDate dueOn) {
}