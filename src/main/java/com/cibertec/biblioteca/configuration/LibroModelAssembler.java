package com.cibertec.biblioteca.configuration;

import com.cibertec.biblioteca.controllers.LibroController;
import com.cibertec.biblioteca.models.LibroDTO;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/** Convierte un LibroDTO en un recurso con enlaces (self y listado). */
@Component
public class LibroModelAssembler implements RepresentationModelAssembler<LibroDTO, EntityModel<LibroDTO>> {

    @Override
    public EntityModel<LibroDTO> toModel(LibroDTO libro) {
        return EntityModel.of(libro,
                linkTo(methodOn(LibroController.class).buscar(libro.getId())).withSelfRel(),
                linkTo(methodOn(LibroController.class).listar()).withRel("libros"));
    }
}
