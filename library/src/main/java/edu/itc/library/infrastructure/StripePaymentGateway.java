package edu.itc.library.infrastructure;

import edu.itc.library.domain.Money;
import edu.itc.library.domain.PaymentGateway;

import java.util.UUID;

/** Infrastructure adapter: realises the {@link PaymentGateway} port via Stripe. */
public class StripePaymentGateway implements PaymentGateway {
    @Override
    public String charge(Money amount) {
        System.out.println("[STRIPE] charging " + amount.amount() + " " + amount.currency());
        return "stripe-charge-" + UUID.randomUUID();
    }
}