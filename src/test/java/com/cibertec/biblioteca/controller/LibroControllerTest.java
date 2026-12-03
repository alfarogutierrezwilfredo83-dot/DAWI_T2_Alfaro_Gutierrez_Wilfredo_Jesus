package com.cibertec.biblioteca.controller;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.exception.CantidadInvalidaException;
import com.cibertec.biblioteca.exception.GlobalExceptionHandler;
import com.cibertec.biblioteca.exception.IsbnDuplicadoException;
import com.cibertec.biblioteca.exception.LibroNoEncontradoException;
import com.cibertec.biblioteca.exception.SinStockException;
import com.cibertec.biblioteca.exception.StockInsuficienteException;
import com.cibertec.biblioteca.service.LibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class LibroControllerTest {

    private static final String VALIDO =
            "{\"titulo\":\"Clean Code\",\"autor\":\"Robert C. Martin\",\"isbn\":\"9780132350884\",\"stock\":10}";

    @Mock
    private LibroService service;

    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        LibroController controller = new LibroController(service);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private LibroResponse respuesta(Long id, int stock) {
        LibroResponse response = new LibroResponse();
        response.setId(id);
        response.setTitulo("Clean Code");
        response.setAutor("Robert C. Martin");
        response.setIsbn("9780132350884");
        response.setStock(stock);
        return response;
    }

    // ------------------------------ POST -------------------------------
    @Test
    void crear_devuelve201() throws Exception {
        when(service.crear(any(LibroRequest.class))).thenReturn(respuesta(1L, 10));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));
    }

    @Test
    void crear_devuelve400SiIsbnNoTiene13Digitos() throws Exception {
        String body = "{\"titulo\":\"X\",\"autor\":\"Y\",\"isbn\":\"123\",\"stock\":1}";

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/libros"));
    }

    @Test
    void crear_devuelve400SiFaltaElTitulo() throws Exception {
        String body = "{\"autor\":\"Y\",\"isbn\":\"9780132350884\",\"stock\":1}";

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crear_devuelve400SiStockEsNegativo() throws Exception {
        String body = "{\"titulo\":\"X\",\"autor\":\"Y\",\"isbn\":\"9780132350884\",\"stock\":-1}";

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crear_devuelve400SiElJsonEsIncorrecto() throws Exception {
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{titulo"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crear_devuelve409SiIsbnDuplicado() throws Exception {
        when(service.crear(any(LibroRequest.class)))
                .thenThrow(new IsbnDuplicadoException("9780132350884"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void crear_devuelve500SiOcurreUnErrorInterno() throws Exception {
        when(service.crear(any(LibroRequest.class))).thenThrow(new RuntimeException("falla"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Error interno del servidor"));
    }

    // ------------------------------- GET -------------------------------
    @Test
    void listar_devuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(respuesta(1L, 5), respuesta(2L, 3)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void buscar_devuelve200() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(respuesta(1L, 5));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }

    @Test
    void buscar_devuelve404SiNoExiste() throws Exception {
        when(service.buscarPorId(100L)).thenThrow(new LibroNoEncontradoException(100L));

        mockMvc.perform(get("/api/libros/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/libros/100"));
    }

    @Test
    void buscar_devuelve400SiElIdNoEsNumerico() throws Exception {
        mockMvc.perform(get("/api/libros/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void metodoNoPermitido_devuelve405() throws Exception {
        mockMvc.perform(patch("/api/libros/1"))
                .andExpect(status().isMethodNotAllowed());
    }

    // ------------------------------- PUT -------------------------------
    @Test
    void actualizar_devuelve200() throws Exception {
        when(service.actualizar(eq(1L), any(LibroRequest.class))).thenReturn(respuesta(1L, 10));

        mockMvc.perform(put("/api/libros/1").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void actualizar_devuelve400SiLosDatosSonInvalidos() throws Exception {
        String body = "{\"titulo\":\"\",\"autor\":\"Y\",\"isbn\":\"9780132350884\",\"stock\":1}";

        mockMvc.perform(put("/api/libros/1").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizar_devuelve404SiNoExiste() throws Exception {
        when(service.actualizar(eq(99L), any(LibroRequest.class)))
                .thenThrow(new LibroNoEncontradoException(99L));

        mockMvc.perform(put("/api/libros/99").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizar_devuelve409SiIsbnPerteneceAOtroLibro() throws Exception {
        when(service.actualizar(eq(1L), any(LibroRequest.class)))
                .thenThrow(new IsbnDuplicadoException("9780132350884"));

        mockMvc.perform(put("/api/libros/1").contentType(MediaType.APPLICATION_JSON).content(VALIDO))
                .andExpect(status().isConflict());
    }

    // ------------------------------ DELETE -----------------------------
    @Test
    void eliminar_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/libros/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void eliminar_devuelve404SiNoExiste() throws Exception {
        doThrow(new LibroNoEncontradoException(99L)).when(service).eliminar(99L);

        mockMvc.perform(delete("/api/libros/99"))
                .andExpect(status().isNotFound());
    }

    // ----------------------------- RESERVAS ----------------------------
    private static final String RESERVA_3 = "{\"cantidad\":3}";

    @Test
    void reservar_devuelve200() throws Exception {
        when(service.reservar(eq(1L), any(ReservaRequest.class))).thenReturn(respuesta(1L, 7));

        mockMvc.perform(post("/api/libros/1/reservas").contentType(MediaType.APPLICATION_JSON).content(RESERVA_3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    void reservar_devuelve400SiFaltaLaCantidad() throws Exception {
        mockMvc.perform(post("/api/libros/1/reservas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reservar_devuelve400SiLaCantidadEsInvalida() throws Exception {
        when(service.reservar(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new CantidadInvalidaException("La cantidad a reservar debe ser mayor que cero"));

        mockMvc.perform(post("/api/libros/1/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reservar_devuelve404SiElLibroNoExiste() throws Exception {
        when(service.reservar(eq(99L), any(ReservaRequest.class)))
                .thenThrow(new LibroNoEncontradoException(99L));

        mockMvc.perform(post("/api/libros/99/reservas").contentType(MediaType.APPLICATION_JSON).content(RESERVA_3))
                .andExpect(status().isNotFound());
    }

    @Test
    void reservar_devuelve409SiNoHayStock() throws Exception {
        when(service.reservar(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new SinStockException("Clean Code"));

        mockMvc.perform(post("/api/libros/1/reservas").contentType(MediaType.APPLICATION_JSON).content(RESERVA_3))
                .andExpect(status().isConflict());
    }

    @Test
    void reservar_devuelve422SiLaCantidadSuperaElStock() throws Exception {
        when(service.reservar(eq(1L), any(ReservaRequest.class)))
                .thenThrow(new StockInsuficienteException(100, 10));

        mockMvc.perform(post("/api/libros/1/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":100}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }
}
