package com.movieticket.common.exception;

/** Thrown for state conflicts - e.g. duplicate email, seat already locked/booked. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
