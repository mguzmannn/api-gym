package com.guzman.api_gym.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.guzman.api_gym.dto.SocioResponse;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.service.SocioService;

@WebMvcTest(SocioController.class)
class SocioControllerTest {

    private static final String URL_BASE = "/api/socios";

    private static final String JSON_VALIDO = """
            {
              "nombre": "Ana",
              "apellido": "Gómez",
              "email": "ana@mail.com",
              "dni": "12345678",
              "telefono": "3431234567"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SocioService socioService;

    private final UUID id = UUID.randomUUID();

    @Test
    void crearDevuelve201ConLaUbicacionDelSocio() throws Exception {
        // Arrange
        when(socioService.crear(any())).thenReturn(socioResponse());

        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL_BASE + "/" + id))
                .andExpect(jsonPath("$.dni").value("12345678"));
    }

    @Test
    void crearConDatosInvalidosDevuelve400YNoLlamaAlService() throws Exception {
        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.dni").exists());

        verify(socioService, never()).crear(any());
    }

    @Test
    void crearConDniRepetidoDevuelve409() throws Exception {
        // Arrange
        String mensajeError = "Ya existe un socio con ese DNI";
        when(socioService.crear(any()))
                .thenThrow(new RecursoDuplicadoException(mensajeError));

        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(mensajeError));
    }

    @Test
    void buscarPorIdDevuelveElSocio() throws Exception {
        // Arrange
        when(socioService.buscarPorId(id)).thenReturn(socioResponse());

        // Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana"));
    }

    @Test
    void buscarSocioInexistenteDevuelve404() throws Exception {
        // Arrange
        String mensaje = "No existe un socio con ese id";
        when(socioService.buscarPorId(id))
                .thenThrow(new RecursoNoEncontradoException(mensaje));

        // Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void listarDevuelveLosSociosActivos() throws Exception {
        // Arrange
        when(socioService.listarActivos()).thenReturn(List.of(socioResponse()));

        // Act + Assert
        mockMvc.perform(get(URL_BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void darDeBajaDevuelve204() throws Exception {
        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/baja", id))
                .andExpect(status().isNoContent());

        verify(socioService).darDeBaja(id);
    }

    @Test
    void darDeBajaSocioInexistenteDevuelve404() throws Exception {
        // Arrange
        String mensaje = "Socio no encontrado";
        doThrow(new RecursoNoEncontradoException(mensaje))
                .when(socioService).darDeBaja(id);

        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/baja", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    private SocioResponse socioResponse() {
        return new SocioResponse(id, "Ana", "Gómez", "ana@mail.com", "3431234567", "12345678",
                LocalDateTime.of(2026, 1, 10, 9, 0), true);
    }
}