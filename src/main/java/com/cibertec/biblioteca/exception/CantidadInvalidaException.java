package com.cibertec.biblioteca.exception;

/** HTTP 400 */
public class CantidadInvalidaException extends RuntimeException {
    public CantidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
