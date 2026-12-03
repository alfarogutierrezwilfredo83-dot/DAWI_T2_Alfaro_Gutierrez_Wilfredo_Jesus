package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.models.LibroDTO;
import com.cibertec.biblioteca.models.ReservaDTO;
import com.cibertec.biblioteca.services.ILibroService;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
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
    private final RepresentationModelAssembler<LibroDTO, EntityModel<LibroDTO>> assembler;

    public LibroController(ILibroService service,
                           RepresentationModelAssembler<LibroDTO, EntityModel<LibroDTO>> assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    // POST /api/libros  -> 201 / 400 / 409
    @PostMapping
    public ResponseEntity<EntityModel<LibroDTO>> crear(@Valid @RequestBody LibroDTO libro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(service.crear(libro)));
    }

    // GET /api/libros  -> 200
    @GetMapping
    public ResponseEntity<List<EntityModel<LibroDTO>>> listar() {
        return ResponseEntity.ok(service.listar().stream().map(assembler::toModel).toList());
    }

    // GET /api/libros/{id}  -> 200 / 404
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<LibroDTO>> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(assembler.toModel(service.buscarPorId(id)));
    }

    // PUT /api/libros/{id}  -> 200 / 400 / 404 / 409
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<LibroDTO>> actualizar(@PathVariable Long id,
                                                            @Valid @RequestBody LibroDTO libro) {
        return ResponseEntity.ok(assembler.toModel(service.actualizar(id, libro)));
    }

    // DELETE /api/libros/{id}  -> 204 / 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/libros/{id}/reservas  -> 200 / 400 / 404 / 409 / 422
    @PostMapping("/{id}/reservas")
    public ResponseEntity<EntityModel<LibroDTO>> reservar(@PathVariable Long id,
                                                          @Valid @RequestBody ReservaDTO reserva) {
        return ResponseEntity.ok(assembler.toModel(service.reservar(id, reserva)));
    }
}
