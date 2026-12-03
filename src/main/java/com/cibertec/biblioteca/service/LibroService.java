package com.cibertec.biblioteca.service;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;

import java.util.List;

public interface LibroService {

    LibroResponse crear(LibroRequest request);

    List<LibroResponse> listar();

    LibroResponse buscarPorId(Long id);

    LibroResponse actualizar(Long id, LibroRequest request);

    void eliminar(Long id);

    LibroResponse reservar(Long id, ReservaRequest request);
}
