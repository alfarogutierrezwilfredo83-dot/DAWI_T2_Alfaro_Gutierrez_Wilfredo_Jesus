package com.cibertec.biblioteca.exceptions;

/** HTTP 404 */
public class LibroNoEncontradoException extends RuntimeException {
    public LibroNoEncontradoException(Long id) {
        super("No se encontró el libro con id " + id);
    }
}
