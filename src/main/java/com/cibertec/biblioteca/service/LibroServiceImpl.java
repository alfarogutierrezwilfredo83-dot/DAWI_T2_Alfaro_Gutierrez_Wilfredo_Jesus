package com.cibertec.biblioteca.service;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.entity.Libro;
import com.cibertec.biblioteca.exception.CantidadInvalidaException;
import com.cibertec.biblioteca.exception.IsbnDuplicadoException;
import com.cibertec.biblioteca.exception.LibroNoEncontradoException;
import com.cibertec.biblioteca.exception.SinStockException;
import com.cibertec.biblioteca.exception.StockInsuficienteException;
import com.cibertec.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibroServiceImpl implements LibroService {

    private final LibroRepository repository;

    public LibroServiceImpl(LibroRepository repository) {
        this.repository = repository;
    }

    private Libro obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new LibroNoEncontradoException(id));
    }

    @Override
    @Transactional
    public LibroResponse crear(LibroRequest request) {
        if (repository.existsByIsbn(request.getIsbn())) {
            throw new IsbnDuplicadoException(request.getIsbn());
        }
        Libro libro = new Libro();
        libro.setTitulo(request.getTitulo().trim());
        libro.setAutor(request.getAutor().trim());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());
        return LibroResponse.desde(repository.save(libro));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return repository.findAll().stream().map(LibroResponse::desde).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse buscarPorId(Long id) {
        return LibroResponse.desde(obtener(id));
    }

    @Override
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = obtener(id);                                   // 404
        if (repository.existsByIsbnAndIdNot(request.getIsbn(), id)) { // 409
            throw new IsbnDuplicadoException(request.getIsbn());
        }
        libro.setTitulo(request.getTitulo().trim());
        libro.setAutor(request.getAutor().trim());
        libro.setIsbn(request.getIsbn());
        libro.setStock(request.getStock());
        return LibroResponse.desde(repository.save(libro));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Libro libro = obtener(id);                                   // 404
        repository.delete(libro);
    }

    @Override
    @Transactional
    public LibroResponse reservar(Long id, ReservaRequest request) {
        Libro libro = obtener(id);                                   // 404

        int cantidad = request.getCantidad();
        if (cantidad <= 0) {                                         // 400
            throw new CantidadInvalidaException("La cantidad a reservar debe ser mayor que cero");
        }
        if (libro.getStock() == 0) {                                 // 409
            throw new SinStockException(libro.getTitulo());
        }
        if (cantidad > libro.getStock()) {                           // 422
            throw new StockInsuficienteException(cantidad, libro.getStock());
        }
        libro.setStock(libro.getStock() - cantidad);                 // 200
        return LibroResponse.desde(repository.save(libro));
    }
}
