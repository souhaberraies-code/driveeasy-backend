package com.driveeasy.vehicule.exception;

/**
 * Exception levée en cas de conflit métier (immatriculation dupliquée, suppression d'un véhicule loué...) (409).
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
