package com.movieticket.payment.service.strategy;

import java.math.BigDecimal;

/**
 * Strategy pattern: each payment method (Card, UPI, Wallet) implements its own
 * mock processing logic. PaymentStrategyFactory picks the right implementation
 * at runtime based on the requested PaymentMethod, so PaymentServiceImpl never
 * needs to know the details of any particular method.
 */
public interface PaymentStrategy {

    /**
     * Simulates processing a payment for the given amount.
     * @return a unique transaction id if the mock processing succeeds
     * @throws com.movieticket.common.exception.PaymentFailedException if the mock processing fails
     */
    String process(BigDecimal amount);

    /** Simulates refunding a previously successful transaction. */
    void refund(String transactionId, BigDecimal amount);
}
