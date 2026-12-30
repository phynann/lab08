package edu.itc.library.domain;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * An amount together with its currency – a value object embedded in the owning entity.
 */
@Embeddable
public record Money(BigDecimal amount, String currency) {
    public Money {
        amount = Objects.requireNonNull(amount, "amount is required");
        currency = Objects.requireNonNull(currency, "currency is required");
    }

    public Money add(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("cannot add amounts with different currencies: " + currency + " vs " + other.currency);
        }
        return new Money(amount.add(other.amount), currency);
    }

    public Money multipliedBy(long factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }
}