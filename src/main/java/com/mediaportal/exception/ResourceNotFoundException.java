package com.mediaportal.exception;

/**
 * Thrown when a requested entity does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super("%s with id %d not found".formatted(resourceName, id));
    }
}
