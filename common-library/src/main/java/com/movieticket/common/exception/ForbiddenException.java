package com.movieticket.common.exception;

/** Thrown when an authenticated user does not have the required role/permission. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
