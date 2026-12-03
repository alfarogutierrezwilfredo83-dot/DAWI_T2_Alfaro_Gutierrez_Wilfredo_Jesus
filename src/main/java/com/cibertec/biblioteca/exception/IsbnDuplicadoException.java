package com.cibertec.biblioteca.exception;

/** HTTP 409 */
public class IsbnDuplicadoException extends RuntimeException {
    public IsbnDuplicadoException(String isbn) {
        super("El ISBN " + isbn + " ya está registrado");
    }
}
