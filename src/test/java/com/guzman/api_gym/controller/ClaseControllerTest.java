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

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.guzman.api_gym.dto.ClaseResponse;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.service.ClaseService;

@WebMvcTest(ClaseController.class)
class ClaseControllerTest {

    private static final String URL_BASE = "/api/clases";
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 1, 10, 9, 0);

    private static final String JSON_VALIDO = """
            {
              "nombre": "Yoga",
              "instructor": "Laura",
              "fechaHoraInicio": "2099-06-10T18:00:00",
              "duracionMinutos": 60,
              "cupoMaximo": 20
            }
            """;

    @TestConfiguration
    static class RelojFijo {
        @Bean
        Clock clock() {
            ZoneId zona = ZoneId.systemDefault();
            return Clock.fixed(AHORA.atZone(zona).toInstant(), zona);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClaseService claseService;

    private final UUID id = UUID.randomUUID();

    @Test
    void listarProximasUsaLaHoraDelServidor() throws Exception {
        when(claseService.listarProximas(AHORA)).thenReturn(List.of(claseResponse()));

        mockMvc.perform(get(URL_BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(claseService).listarProximas(AHORA);
    }

    @Test
    void crearConFechaPasadaDevuelve400() throws Exception {
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO.replace("2099", "2020")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.fechaHoraInicio").exists());

        verify(claseService, never()).crear(any());
    }

    @Test
    void crearDevuelve201ConLaUbicacionDeLaClase() throws Exception{
        //Arrange
        when(claseService.crear(any())).thenReturn(claseResponse());

        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL_BASE + "/" + id))
                .andExpect(jsonPath("$.nombre").value("Yoga"));
            
    }

    @Test
    void crearClaseRepetidaDevuelve409() throws Exception {
        // Arrange
        String mensaje = "Esta clase ya existe";
        when(claseService.crear(any()))
                .thenThrow(new RecursoDuplicadoException(mensaje));

        // Act + Assert
        mockMvc.perform(post(URL_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void buscarPorIdDevuelveLaClase() throws Exception{
        //Arrange
        when(claseService.buscarPorId(id)).thenReturn(claseResponse());

        //Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructor").value(claseResponse().instructor()));
    }

    @Test
    void buscarClaseInexistenteDevuelve404() throws Exception{
        //Arrange
        String mensaje = "Esta clase no existe";
        when(claseService.buscarPorId(id)).thenThrow(new RecursoNoEncontradoException(mensaje));

        //Act + Assert
        mockMvc.perform(get(URL_BASE + "/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    @Test
    void desactivarDevuelve204() throws Exception{
        //Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/desactivacion", id))
                .andExpect(status().isNoContent());

        verify(claseService).desactivar(id);
    }

    @Test
    void activarDevuelve204() throws Exception{
        //Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/activacion", id))
                .andExpect(status().isNoContent());

        verify(claseService).activar(id);
    }

    @Test
    void desactivarClaseInexistenteDevuelve404() throws Exception{
        // Arrange
        String mensaje = "Clase no encontrada";
         doThrow(new RecursoNoEncontradoException(mensaje))
                .when(claseService).desactivar(id);

        //Act + Assert
        mockMvc.perform(patch(URL_BASE + "/{id}/desactivacion", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(mensaje));
    }

    private ClaseResponse claseResponse() {
        return new ClaseResponse(id, "Yoga", "Laura",
                LocalDateTime.of(2099, 6, 10, 18, 0), 60, 20, true);
    }
}