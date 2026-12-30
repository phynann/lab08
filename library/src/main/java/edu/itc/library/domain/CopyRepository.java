package edu.itc.library.domain;

import java.util.Optional;

/** Port: persistence access for copies. Implemented by Spring Data adapters. */
public interface CopyRepository {
    Copy save(Copy copy);

    Optional<Copy> findByBarcode(String barcode);
}