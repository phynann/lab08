package edu.itc.library.web;

import java.util.UUID;

/** DTO: a member transferred to the web layer. */
public record MemberDto(UUID id, String name, int activeLoans) {
}