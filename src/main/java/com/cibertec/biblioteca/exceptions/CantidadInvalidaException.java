package com.cibertec.biblioteca.exceptions;

/** HTTP 400 */
public class CantidadInvalidaException extends RuntimeException {
    public CantidadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
