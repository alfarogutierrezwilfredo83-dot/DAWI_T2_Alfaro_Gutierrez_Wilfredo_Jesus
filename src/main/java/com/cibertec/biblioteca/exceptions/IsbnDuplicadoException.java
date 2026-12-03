package com.cibertec.biblioteca.exceptions;

/** HTTP 409 */
public class IsbnDuplicadoException extends RuntimeException {
    public IsbnDuplicadoException(String isbn) {
        super("El ISBN " + isbn + " ya está registrado");
    }
}
