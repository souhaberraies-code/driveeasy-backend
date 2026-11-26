package com.driveeasy.vehicule.exception;

/**
 * Exception levée lorsqu'un véhicule demandé est introuvable (404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
