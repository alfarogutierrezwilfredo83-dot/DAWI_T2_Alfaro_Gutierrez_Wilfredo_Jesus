package com.cibertec.biblioteca.models;

import jakarta.validation.constraints.NotNull;

public class ReservaDTO {

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
