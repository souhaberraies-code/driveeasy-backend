package com.driveeasy.vehicule.exception;

/**
 * Exception levée lorsque les données ou règles de validation métier sont invalides (400).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
