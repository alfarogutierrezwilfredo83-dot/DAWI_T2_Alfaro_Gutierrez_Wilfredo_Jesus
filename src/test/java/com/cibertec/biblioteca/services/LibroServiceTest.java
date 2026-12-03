package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.models.LibroDTO;
import com.cibertec.biblioteca.models.LibroEntity;
import com.cibertec.biblioteca.models.ReservaDTO;
import com.cibertec.biblioteca.repositories.ILibroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private ILibroRepository repository;

    @InjectMocks
    private LibroService service;

    private LibroEntity libro(Long id, int stock) {
        LibroEntity libro = new LibroEntity();
        libro.setId(id);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert C. Martin");
        libro.setIsbn("9780132350884");
        libro.setStock(stock);
        return libro;
    }

    private LibroDTO dto(String isbn, int stock) {
        LibroDTO dto = new LibroDTO();
        dto.setTitulo("  Clean Code ");
        dto.setAutor(" Robert C. Martin ");
        dto.setIsbn(isbn);
        dto.setStock(stock);
        return dto;
    }

    private ReservaDTO reserva(int cantidad) {
        ReservaDTO reserva = new ReservaDTO();
        reserva.setCantidad(cantidad);
        return reserva;
    }

    private void assertEstado(HttpStatus esperado, Executable accion) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, accion);
        assertEquals(esperado, ex.getStatusCode());
    }

    // ------------------------------ crear ------------------------------
    @Test
    void crear_guardaLibroCuandoIsbnNoExiste() {
        when(repository.existsByIsbn("9780132350884")).thenReturn(false);
        when(repository.save(any(LibroEntity.class))).thenAnswer(inv -> {
            LibroEntity l = inv.getArgument(0);
            l.setId(1L);
            return l;
        });

        LibroDTO response = service.crear(dto("9780132350884", 10));

        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getTitulo());
        assertEquals("Robert C. Martin", response.getAutor());
        assertEquals(10, response.getStock());
    }

    @Test
    void crear_lanza409SiIsbnDuplicado() {
        when(repository.existsByIsbn("9780132350884")).thenReturn(true);

        assertEstado(HttpStatus.CONFLICT, () -> service.crear(dto("9780132350884", 10)));
        verify(repository, never()).save(any(LibroEntity.class));
    }

    // ----------------------------- consultas ---------------------------
    @Test
    void listar_devuelveTodosLosLibros() {
        when(repository.findAll()).thenReturn(List.of(libro(1L, 5), libro(2L, 3)));

        List<LibroDTO> lista = service.listar();

        assertEquals(2, lista.size());
        assertEquals(2L, lista.get(1).getId());
    }

    @Test
    void buscarPorId_devuelveElLibro() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 5)));

        assertEquals("9780132350884", service.buscarPorId(1L).getIsbn());
    }

    @Test
    void buscarPorId_lanza404SiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEstado(HttpStatus.NOT_FOUND, () -> service.buscarPorId(99L));
    }

    // ---------------------------- actualizar ---------------------------
    @Test
    void actualizar_modificaLosDatos() {
        LibroEntity existente = libro(1L, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByIsbnAndIdNot("9780134685991", 1L)).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        LibroDTO response = service.actualizar(1L, dto("9780134685991", 20));

        assertEquals("9780134685991", response.getIsbn());
        assertEquals(20, response.getStock());
    }

    @Test
    void actualizar_lanza404SiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEstado(HttpStatus.NOT_FOUND, () -> service.actualizar(99L, dto("9780134685991", 1)));
    }

    @Test
    void actualizar_lanza409SiIsbnPerteneceAOtroLibro() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 5)));
        when(repository.existsByIsbnAndIdNot("9780134685991", 1L)).thenReturn(true);

        assertEstado(HttpStatus.CONFLICT, () -> service.actualizar(1L, dto("9780134685991", 1)));
        verify(repository, never()).save(any(LibroEntity.class));
    }

    // ----------------------------- eliminar ----------------------------
    @Test
    void eliminar_borraElLibroExistente() {
        LibroEntity existente = libro(1L, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_lanza404SiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEstado(HttpStatus.NOT_FOUND, () -> service.eliminar(99L));
        verify(repository, never()).delete(any(LibroEntity.class));
    }

    // ------------------------------ reservar ---------------------------
    @Test
    void reservar_descuentaElStock() {
        LibroEntity existente = libro(1L, 10);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        assertEquals(7, service.reservar(1L, reserva(3)).getStock());
    }

    @Test
    void reservar_permiteReservarTodoElStock() {
        LibroEntity existente = libro(1L, 4);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        assertEquals(0, service.reservar(1L, reserva(4)).getStock());
    }

    @Test
    void reservar_lanza404SiLibroNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEstado(HttpStatus.NOT_FOUND, () -> service.reservar(99L, reserva(1)));
    }

    @Test
    void reservar_lanza400SiCantidadEsCero() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        assertEstado(HttpStatus.BAD_REQUEST, () -> service.reservar(1L, reserva(0)));
    }

    @Test
    void reservar_lanza400SiCantidadEsNegativa() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        assertEstado(HttpStatus.BAD_REQUEST, () -> service.reservar(1L, reserva(-5)));
        verify(repository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservar_lanza409SiNoHayStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 0)));

        assertEstado(HttpStatus.CONFLICT, () -> service.reservar(1L, reserva(1)));
    }

    @Test
    void reservar_lanza422SiCantidadSuperaElStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        assertEstado(HttpStatus.UNPROCESSABLE_ENTITY, () -> service.reservar(1L, reserva(100)));
        verify(repository, never()).save(any(LibroEntity.class));
    }
}
