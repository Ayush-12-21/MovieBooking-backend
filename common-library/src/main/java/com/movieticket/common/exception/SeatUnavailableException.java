package com.movieticket.common.exception;

/** Thrown when one or more requested seats are already locked or booked for a show. */
public class SeatUnavailableException extends RuntimeException {
    public SeatUnavailableException(String message) {
        super(message);
    }
}
