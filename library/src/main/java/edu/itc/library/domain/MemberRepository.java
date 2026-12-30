package edu.itc.library.domain;

import java.util.Optional;
import java.util.UUID;

/** Port: persistence access for members. Implemented by Spring Data adapters. */
public interface MemberRepository {
    Member save(Member member);

    Optional<Member> findById(UUID id);
}