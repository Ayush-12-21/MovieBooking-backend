package com.movieticket.common.exception;

/** Thrown when a downstream service-to-service REST call fails or times out. */
public class ExternalServiceException extends RuntimeException {
    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
