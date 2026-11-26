package com.driveeasy.location.exception;

/**
 * Exception levée en cas de conflit de statut ou de réservation sur la période (409).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
