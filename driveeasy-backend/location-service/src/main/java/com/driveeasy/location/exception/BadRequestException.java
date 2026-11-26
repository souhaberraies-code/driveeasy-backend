package com.driveeasy.location.exception;

/**
 * Exception levée lorsqu'une règle métier ou un paramètre est invalide (400).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
