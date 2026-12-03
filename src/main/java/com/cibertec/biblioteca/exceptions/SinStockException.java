package com.cibertec.biblioteca.exceptions;

/** HTTP 409 - el libro no tiene ningún ejemplar disponible */
public class SinStockException extends RuntimeException {
    public SinStockException(String titulo) {
        super("El libro '" + titulo + "' no tiene stock disponible");
    }
}
