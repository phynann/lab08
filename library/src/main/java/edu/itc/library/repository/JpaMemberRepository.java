package edu.itc.library.repository;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.MemberRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/** Spring Data adapter realizing the {@link MemberRepository} port. */
@Repository
public interface JpaMemberRepository extends JpaRepository<Member, UUID>, MemberRepository {
    @Override
    Optional<Member> findById(UUID id);
}