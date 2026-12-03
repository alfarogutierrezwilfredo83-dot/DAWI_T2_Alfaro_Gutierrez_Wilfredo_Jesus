package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.models.LibroDTO;
import com.cibertec.biblioteca.models.ReservaDTO;
import com.cibertec.biblioteca.services.ILibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final ILibroService service;

    public LibroController(ILibroService service) {
        this.service = service;
    }

    // POST /api/libros  -> 201
    @PostMapping
    public ResponseEntity<LibroDTO> crear(@Valid @RequestBody LibroDTO libro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(libro));
    }

    // GET /api/libros  -> 200
    @GetMapping
    public ResponseEntity<List<LibroDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET /api/libros/{id}  -> 200 / 404
    @GetMapping("/{id}")
    public ResponseEntity<LibroDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // PUT /api/libros/{id}  -> 200 / 400 / 404 / 409
    @PutMapping("/{id}")
    public ResponseEntity<LibroDTO> actualizar(@PathVariable Long id, @Valid @RequestBody LibroDTO libro) {
        return ResponseEntity.ok(service.actualizar(id, libro));
    }

    // DELETE /api/libros/{id}  -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/libros/{id}/reservas  -> 200 / 400 / 404 / 409 / 422
    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroDTO> reservar(@PathVariable Long id, @Valid @RequestBody ReservaDTO reserva) {
        return ResponseEntity.ok(service.reservar(id, reserva));
    }
}
