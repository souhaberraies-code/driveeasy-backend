package com.driveeasy.location.exception;

/**
 * Exception levée lorsqu'une location ou ressource liée est introuvable (404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
