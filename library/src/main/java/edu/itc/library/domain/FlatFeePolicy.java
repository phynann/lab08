package edu.itc.library.domain;

public class FlatFeePolicy extends FeePolicy {
    private static final Money FLAT_FEE = Money.of("5.00");

    @Override
    protected Money fee(long daysLate) {
        return FLAT_FEE;
    }

    @Override
    protected Money cap() {
        return Money.MAX;
    }
}
