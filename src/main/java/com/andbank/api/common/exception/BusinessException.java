package com.andbank.api.common.exception;

/**
 * Se lanza ante una violacion de regla de negocio. El GlobalExceptionHandler la traduce a HTTP 409.
 * CONVENCION DEL PROYECTO: las validaciones de negocio viven en el service y usan esta excepcion.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
