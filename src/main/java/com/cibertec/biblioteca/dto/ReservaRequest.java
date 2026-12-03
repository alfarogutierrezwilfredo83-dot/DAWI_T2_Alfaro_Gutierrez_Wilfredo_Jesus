package com.cibertec.biblioteca.dto;

import jakarta.validation.constraints.NotNull;

public class ReservaRequest {

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
