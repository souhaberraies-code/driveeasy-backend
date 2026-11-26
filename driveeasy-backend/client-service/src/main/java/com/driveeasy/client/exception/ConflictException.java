package com.driveeasy.client.exception;

/**
 * Exception levée en cas de conflit (CIN, email ou permis déjà existant, ou suppression avec location active) (409).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
