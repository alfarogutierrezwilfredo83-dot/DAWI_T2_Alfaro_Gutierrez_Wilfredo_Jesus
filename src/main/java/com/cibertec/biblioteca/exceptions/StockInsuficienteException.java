package com.cibertec.biblioteca.exceptions;

/** HTTP 422 - la cantidad solicitada supera el stock */
public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(int solicitada, int disponible) {
        super("Stock insuficiente: se solicitaron " + solicitada + " ejemplares y solo hay " + disponible);
    }
}
