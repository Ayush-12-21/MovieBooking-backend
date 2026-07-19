package com.movieticket.common.exception;

/** Thrown when a requested entity (user, movie, show, seat, booking, payment...) cannot be found. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
