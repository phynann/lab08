package edu.itc.library.domain;

import java.util.Objects;

public record Email(String value) {
    public Email {
        Objects.requireNonNull(value, "email value must not be null");
        if (!value.contains("@")) {
            throw new IllegalArgumentException("invalid email: " + value);
        }
    }
}
