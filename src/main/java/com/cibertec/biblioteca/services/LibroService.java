package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.models.LibroDTO;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.ReservaDTO;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LibroService implements ILibroService {

    private final ILibroRepository repository;

    public LibroService(ILibroRepository repository) {
        this.repository = repository;
    }

    // ---------------------------- mapeo ----------------------------
    private LibroDTO aDTO(LibroEntity entity) {
        LibroDTO dto = new LibroDTO();
        dto.setId(entity.getId());
        dto.setTitulo(entity.getTitulo());
        dto.setAutor(entity.getAutor());
        dto.setIsbn(entity.getIsbn());
        dto.setStock(entity.getStock());
        return dto;
    }

    private void copiarDatos(LibroDTO dto, LibroEntity entity) {
        entity.setTitulo(dto.getTitulo().trim());
        entity.setAutor(dto.getAutor().trim());
        entity.setIsbn(dto.getIsbn());
        entity.setStock(dto.getStock());
    }

    private LibroEntity obtener(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el libro con id " + id));
    }

    // ---------------------------- casos de uso ----------------------------
    @Override
    @Transactional
    public LibroDTO crear(LibroDTO libro) {
        if (repository.existsByIsbn(libro.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El ISBN " + libro.getIsbn() + " ya está registrado");
        }
        LibroEntity entity = new LibroEntity();
        copiarDatos(libro, entity);
        return aDTO(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroDTO> listar() {
        return repository.findAll().stream().map(this::aDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroDTO buscarPorId(Long id) {
        return aDTO(obtener(id));
    }

    @Override
    @Transactional
    public LibroDTO actualizar(Long id, LibroDTO libro) {
        LibroEntity entity = obtener(id);                                // 404
        if (repository.existsByIsbnAndIdNot(libro.getIsbn(), id)) {      // 409
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El ISBN " + libro.getIsbn() + " pertenece a otro libro");
        }
        copiarDatos(libro, entity);
        return aDTO(repository.save(entity));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        repository.delete(obtener(id));                                  // 404
    }

    @Override
    @Transactional
    public LibroDTO reservar(Long id, ReservaDTO reserva) {
        LibroEntity entity = obtener(id);                                // 404

        int cantidad = reserva.getCantidad();
        if (cantidad <= 0) {                                             // 400
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La cantidad a reservar debe ser mayor que cero");
        }
        if (entity.getStock() == 0) {                                    // 409
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El libro '" + entity.getTitulo() + "' no tiene stock disponible");
        }
        if (cantidad > entity.getStock()) {                              // 422
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Stock insuficiente: se solicitaron " + cantidad + " ejemplares y solo hay " + entity.getStock());
        }
        entity.setStock(entity.getStock() - cantidad);                   // 200
        return aDTO(repository.save(entity));
    }
}
