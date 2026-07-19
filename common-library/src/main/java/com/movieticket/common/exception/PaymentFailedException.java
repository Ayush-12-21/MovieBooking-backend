package com.movieticket.common.exception;

/** Thrown when mock payment processing fails. */
public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
