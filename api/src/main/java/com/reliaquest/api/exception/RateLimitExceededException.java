package com.reliaquest.api.exception;

/** Thrown when the mock server rate limit is exceeded after retry attempts. */
public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException(String message) {
        super(message);
    }
}
