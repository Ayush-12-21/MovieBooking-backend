package com.movieticket.common.exception;

/** Thrown when the caller sends a structurally valid but semantically invalid request. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
