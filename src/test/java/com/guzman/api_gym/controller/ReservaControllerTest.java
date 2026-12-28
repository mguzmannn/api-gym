package com.guzman.api_gym.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.guzman.api_gym.dto.ReservaRequest;
import com.guzman.api_gym.dto.ReservaResponse;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.exception.ReglaNegocioException;
import com.guzman.api_gym.exception.TransicionInvalidaException;
import com.guzman.api_gym.service.ReservaService;

@WebMvcTest(ReservaController.class)
class ReservaControllerTest {

    private static final String URL_BASE = "/api/reservas";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservaService reservaService;

    private final UUID id = UUID.randomUUID();
    private final UUID socioId = UUID.randomUUID();
    private final UUID claseId = UUID.randomUUID();

    @Test
    void crearDevuelve201ConLaUbicacionDeLaReserva() throws Exception {
        // Arrange
        when(reservaService.crear(new ReservaRequest(socioId, claseId)))
                .thenReturn(reservaResponse(EstadoReserva.PENDIENTE, null));

        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL_BASE + "/" + id))
                .andExpect(jsonPath("$.estado").value(EstadoReserva.PENDIENTE.name()));
    }

    @Test
    void crearSinDatosDevuelve400() throws Exception {
        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.socioId").exists())
                .andExpect(jsonPath("$.errores.claseId").exists());

        verify(reservaService, never()).crear(any());
    }

    @Test
    void buscarPorIdDevuelveLaReserva() throws Exception {
        // Arrange
        ReservaResponse response = reservaResponse(EstadoReserva.PENDIENTE, null);
        when(reservaService.buscarPorId(id)).thenReturn(response);

        // Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claseNombre").value(response.claseNombre()));
    }

    @Test
    void buscarReservaInexistenteDevuelve404() throws Exception {
        // Arrange
        String mensaje = "No existe esa reserva";
        when(reservaService.buscarPorId(id)).thenThrow(new RecursoNoEncontradoException(mensaje));

        // Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void listarPorSocioDevuelveSusReservas() throws Exception {
        // Arrange
        ReservaResponse response = reservaResponse(EstadoReserva.PENDIENTE, null);
        when(reservaService.listarPorSocio(socioId)).thenReturn(List.of(response));

        // Act + Assert
        mockMvc.perform(get(URL_BASE)
                        .param("socioId", socioId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listarSinSocioIdDevuelve400() throws Exception {
        // Act + Assert
        mockMvc.perform(get(URL_BASE))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(reservaService);
    }

    @Test
    void confirmarDevuelveLaReservaConfirmada() throws Exception {
        // Arrange
        when(reservaService.confirmar(id))
                .thenReturn(reservaResponse(EstadoReserva.CONFIRMADA, null));

        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/confirmacion", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(EstadoReserva.CONFIRMADA.name()));
    }

    @Test
    void confirmarSinCupoDevuelve409() throws Exception {
        // Arrange
        String mensaje = "No hay cupo disponible";
        when(reservaService.confirmar(id)).thenThrow(new ReglaNegocioException(mensaje));

        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/confirmacion", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void cancelarDevuelveLaPenalizacionCobrada() throws Exception {
        // Arrange
        when(reservaService.cancelar(id))
                .thenReturn(reservaResponse(EstadoReserva.CANCELADA, new BigDecimal("2000")));

        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/cancelacion", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value(EstadoReserva.CANCELADA.name()))
                .andExpect(jsonPath("$.penalizacionAplicada").value(2000));
    }

    @Test
    void cancelarReservaYaCanceladaDevuelve409() throws Exception {
        // Arrange
        String mensaje = "La reserva ya se encuentra cancelada";
        when(reservaService.cancelar(id)).thenThrow(new TransicionInvalidaException(mensaje));

        // Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/cancelacion", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    private String jsonValido() {
        return """
                {
                  "socioId": "%s",
                  "claseId": "%s"
                }
                """.formatted(socioId, claseId);
    }

    private ReservaResponse reservaResponse(EstadoReserva estado, BigDecimal penalizacion) {
        LocalDateTime inicio = LocalDateTime.of(2026, 1, 10, 18, 0);
        return new ReservaResponse(id, socioId, claseId, "Yoga", inicio, estado,
                inicio.minusDays(1), null, null, penalizacion);
    }
}