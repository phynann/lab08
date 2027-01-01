package edu.itc.library.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {
    public static final Money ZERO = Money.of("0.00");
    public static final Money MAX = new Money(BigDecimal.valueOf(Long.MAX_VALUE), "EUR");

    public Money {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount), "EUR");
    }

    public Money times(long factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)), currency);
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, "other must not be null");
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Currency mismatch: " + currency + " vs " + other.currency);
        }
        return new Money(amount.add(other.amount), currency);
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public static Money min(Money a, Money b) {
        return a.amount.compareTo(b.amount) <= 0 ? a : b;
    }
}
