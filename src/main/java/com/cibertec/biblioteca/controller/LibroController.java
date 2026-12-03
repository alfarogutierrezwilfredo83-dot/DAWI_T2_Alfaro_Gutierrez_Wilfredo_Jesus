package com.cibertec.biblioteca.controller;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    // POST /api/libros  -> 201
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    // GET /api/libros  -> 200
    @GetMapping
    public ResponseEntity<List<LibroResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET /api/libros/{id}  -> 200 / 404
    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // PUT /api/libros/{id}  -> 200 / 400 / 404 / 409
    @PutMapping("/{id}")
    public ResponseEntity<LibroResponse> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    // DELETE /api/libros/{id}  -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/libros/{id}/reservas  -> 200 / 400 / 404 / 409 / 422
    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponse> reservar(@PathVariable Long id,
                                                  @Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.ok(service.reservar(id, request));
    }
}
