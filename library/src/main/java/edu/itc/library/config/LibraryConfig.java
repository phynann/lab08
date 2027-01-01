package edu.itc.library.config;

import edu.itc.library.domain.DailyFeePolicy;
import edu.itc.library.domain.FeePolicy;
import edu.itc.library.domain.Money;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.math.BigDecimal;

@Configuration
public class LibraryConfig {
    @Bean
    @Primary
    public FeePolicy feePolicy() {
        return new DailyFeePolicy(
                new Money(new BigDecimal("0.50"), "USD"),
                new Money(new BigDecimal("20.00"), "USD"));
    }
}