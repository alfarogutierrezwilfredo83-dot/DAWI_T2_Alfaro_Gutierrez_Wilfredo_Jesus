package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.models.LibroDTO;
import com.cibertec.biblioteca.models.ReservaDTO;

import java.util.List;

public interface ILibroService {

    LibroDTO crear(LibroDTO libro);

    List<LibroDTO> listar();

    LibroDTO buscarPorId(Long id);

    LibroDTO actualizar(Long id, LibroDTO libro);

    void eliminar(Long id);

    LibroDTO reservar(Long id, ReservaDTO reserva);
}
