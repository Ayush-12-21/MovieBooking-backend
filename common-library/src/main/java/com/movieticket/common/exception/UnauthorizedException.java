package com.movieticket.common.exception;

/** Thrown for authentication failures - bad credentials, missing/invalid/expired JWT. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
