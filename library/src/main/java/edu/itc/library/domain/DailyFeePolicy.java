package edu.itc.library.domain;

public class DailyFeePolicy extends FeePolicy {
    private static final Money RATE_PER_DAY = Money.of("0.50");
    private static final Money CAP = Money.of("20.00");

    @Override
    protected Money fee(long daysLate) {
        return RATE_PER_DAY.times(daysLate);
    }

    @Override
    protected Money cap() {
        return CAP;
    }
}
