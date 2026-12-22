package com.mediaportal.exception;

/**
 * Thrown when a request conflicts with the current state of stored data,
 * for example when a unique business key is already taken.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
