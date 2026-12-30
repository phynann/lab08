package edu.itc.library.repository;

import edu.itc.library.domain.Copy;
import edu.itc.library.domain.CopyRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Spring Data adapter realizing the {@link CopyRepository} port. */
@Repository
public interface JpaCopyRepository extends JpaRepository<Copy, String>, CopyRepository {
    @Override
    Optional<Copy> findByBarcode(String barcode);
}