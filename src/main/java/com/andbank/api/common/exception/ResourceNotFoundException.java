package com.andbank.api.common.exception;

/**
 * Se lanza cuando no se encuentra un recurso. El GlobalExceptionHandler la traduce a HTTP 404.
 * CONVENCION DEL PROYECTO: nunca devolver 404 a mano en el controller; lanzar esta excepcion.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
