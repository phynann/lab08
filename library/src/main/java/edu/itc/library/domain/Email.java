package edu.itc.library.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A member's email address – a value object embedded in the owning entity.
 */
@Embeddable
public record Email(String email) {
    private static final Pattern PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public Email {
        Objects.requireNonNull(email, "email is required");
        if (!PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("not a valid email address: " + email);
        }
    }
}