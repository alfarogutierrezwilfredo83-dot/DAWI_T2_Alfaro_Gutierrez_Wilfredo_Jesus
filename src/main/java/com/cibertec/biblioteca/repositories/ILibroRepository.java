package com.cibertec.biblioteca.repositories;

import com.cibertec.biblioteca.models.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ILibroRepository extends JpaRepository<LibroEntity, Long> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);
}
