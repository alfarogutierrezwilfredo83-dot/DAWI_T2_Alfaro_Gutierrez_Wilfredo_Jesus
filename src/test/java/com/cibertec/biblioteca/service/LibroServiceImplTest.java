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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceImplTest {

    @Mock
    private LibroRepository repository;

    @InjectMocks
    private LibroServiceImpl service;

    private Libro libro(Long id, int stock) {
        Libro libro = new Libro();
        libro.setId(id);
        libro.setTitulo("Clean Code");
        libro.setAutor("Robert C. Martin");
        libro.setIsbn("9780132350884");
        libro.setStock(stock);
        return libro;
    }

    private LibroRequest request(String isbn, int stock) {
        LibroRequest request = new LibroRequest();
        request.setTitulo("  Clean Code ");
        request.setAutor(" Robert C. Martin ");
        request.setIsbn(isbn);
        request.setStock(stock);
        return request;
    }

    private ReservaRequest reserva(int cantidad) {
        ReservaRequest request = new ReservaRequest();
        request.setCantidad(cantidad);
        return request;
    }

    // ------------------------------ crear ------------------------------
    @Test
    void crear_guardaLibroCuandoIsbnNoExiste() {
        when(repository.existsByIsbn("9780132350884")).thenReturn(false);
        when(repository.save(any(Libro.class))).thenAnswer(inv -> {
            Libro l = inv.getArgument(0);
            l.setId(1L);
            return l;
        });

        LibroResponse response = service.crear(request("9780132350884", 10));

        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getTitulo());
        assertEquals("Robert C. Martin", response.getAutor());
        assertEquals(10, response.getStock());
    }

    @Test
    void crear_lanzaConflictoSiIsbnDuplicado() {
        when(repository.existsByIsbn("9780132350884")).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class, () -> service.crear(request("9780132350884", 10)));
        verify(repository, never()).save(any(Libro.class));
    }

    // ----------------------------- consultas ---------------------------
    @Test
    void listar_devuelveTodosLosLibros() {
        when(repository.findAll()).thenReturn(List.of(libro(1L, 5), libro(2L, 3)));

        List<LibroResponse> lista = service.listar();

        assertEquals(2, lista.size());
        assertEquals(2L, lista.get(1).getId());
    }

    @Test
    void buscarPorId_devuelveElLibro() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 5)));

        assertEquals("9780132350884", service.buscarPorId(1L).getIsbn());
    }

    @Test
    void buscarPorId_lanzaNotFoundSiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    // ---------------------------- actualizar ---------------------------
    @Test
    void actualizar_modificaLosDatos() {
        Libro existente = libro(1L, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.existsByIsbnAndIdNot("9780134685991", 1L)).thenReturn(false);
        when(repository.save(existente)).thenReturn(existente);

        LibroResponse response = service.actualizar(1L, request("9780134685991", 20));

        assertEquals("9780134685991", response.getIsbn());
        assertEquals(20, response.getStock());
    }

    @Test
    void actualizar_lanzaNotFoundSiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class,
                () -> service.actualizar(99L, request("9780134685991", 1)));
    }

    @Test
    void actualizar_lanzaConflictoSiIsbnPerteneceAOtroLibro() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 5)));
        when(repository.existsByIsbnAndIdNot("9780134685991", 1L)).thenReturn(true);

        assertThrows(IsbnDuplicadoException.class,
                () -> service.actualizar(1L, request("9780134685991", 1)));
        verify(repository, never()).save(any(Libro.class));
    }

    // ----------------------------- eliminar ----------------------------
    @Test
    void eliminar_borraElLibroExistente() {
        Libro existente = libro(1L, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));

        service.eliminar(1L);

        verify(repository).delete(existente);
    }

    @Test
    void eliminar_lanzaNotFoundSiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class, () -> service.eliminar(99L));
        verify(repository, never()).delete(any(Libro.class));
    }

    // ------------------------------ reservar ---------------------------
    @Test
    void reservar_descuentaElStock() {
        Libro existente = libro(1L, 10);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        LibroResponse response = service.reservar(1L, reserva(3));

        assertEquals(7, response.getStock());
    }

    @Test
    void reservar_permiteReservarTodoElStock() {
        Libro existente = libro(1L, 4);
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        assertEquals(0, service.reservar(1L, reserva(4)).getStock());
    }

    @Test
    void reservar_lanzaNotFoundSiLibroNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LibroNoEncontradoException.class, () -> service.reservar(99L, reserva(1)));
    }

    @Test
    void reservar_lanzaBadRequestSiCantidadEsCero() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        assertThrows(CantidadInvalidaException.class, () -> service.reservar(1L, reserva(0)));
    }

    @Test
    void reservar_lanzaBadRequestSiCantidadEsNegativa() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        assertThrows(CantidadInvalidaException.class, () -> service.reservar(1L, reserva(-5)));
        verify(repository, never()).save(any(Libro.class));
    }

    @Test
    void reservar_lanzaConflictSiNoHayStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 0)));

        assertThrows(SinStockException.class, () -> service.reservar(1L, reserva(1)));
    }

    @Test
    void reservar_lanzaUnprocessableSiCantidadSuperaElStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(libro(1L, 10)));

        StockInsuficienteException ex = assertThrows(StockInsuficienteException.class,
                () -> service.reservar(1L, reserva(100)));
        assertEquals("Stock insuficiente: se solicitaron 100 ejemplares y solo hay 10", ex.getMessage());
        verify(repository, never()).save(any(Libro.class));
    }
}
