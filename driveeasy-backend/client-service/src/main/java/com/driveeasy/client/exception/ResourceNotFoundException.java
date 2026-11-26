package com.driveeasy.client.exception;

/**
 * Exception levée lorsqu'un client est introuvable (404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
