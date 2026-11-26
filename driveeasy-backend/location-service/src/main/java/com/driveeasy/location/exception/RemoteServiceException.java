package com.driveeasy.location.exception;

/**
 * Exception levée lorsqu'un appel inter-services échoue après compensation éventuelle (503).
 */
public class RemoteServiceException extends RuntimeException {
    public RemoteServiceException(String message) {
        super(message);
    }
}
