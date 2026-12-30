package edu.itc.library.domain;

/** Port: charging a customer. Implemented by infrastructure adapters. */
public interface PaymentGateway {
    String charge(Money amount);
}