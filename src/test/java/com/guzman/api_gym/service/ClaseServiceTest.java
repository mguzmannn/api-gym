package com.guzman.api_gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.guzman.api_gym.dto.ClaseRequest;
import com.guzman.api_gym.dto.ClaseResponse;
import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.repository.ClaseRepository;

@ExtendWith(MockitoExtension.class)
class ClaseServiceTest {

    @Mock
    private ClaseRepository claseRepository;

    @InjectMocks
    private ClaseService claseService;

    private final LocalDateTime fecha = LocalDateTime.of(2027, 1, 10, 18, 0);

    private final ClaseRequest request = new ClaseRequest(
            "Spinning", "Laura Fernández", fecha, 60, 20);

    private Clase crearClase() {
        return new Clase("Spinning", "Laura Fernández", fecha, 60, 20);
    }

    @Test
    void crear_cuandoElNombreYaTieneClaseEnEseHorario_lanzaExcepcionYNoGuarda() {
        // Arrange: ya hay un Spinning activo a esa hora
        when(claseRepository.existsByNombreAndFechaHoraInicioAndActivaTrue(request.nombre(), fecha))
                .thenReturn(true);

        // Act + Assert
        assertThrows(RecursoDuplicadoException.class, () -> claseService.crear(request));

        // Assert: nunca se intentó guardar
        verify(claseRepository, never()).save(any());
    }

    @Test
    void crear_cuandoElInstructorYaTieneClaseEnEseHorario_lanzaExcepcionYNoGuarda() {
        // Arrange
        when(claseRepository.existsByInstructorAndFechaHoraInicioAndActivaTrue(request.instructor(), fecha))
                .thenReturn(true);

        // Act + Assert
        assertThrows(RecursoDuplicadoException.class, () -> claseService.crear(request));

        // Assert
        verify(claseRepository, never()).save(any());
    }

    @Test
    void crear_conDatosNuevos_guardaYDevuelveLaClase() {
        // Arrange
        when(claseRepository.save(any(Clase.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ClaseResponse response = claseService.crear(request);

        // Assert
        assertEquals(request.nombre(), response.nombre());
        assertEquals(request.instructor(), response.instructor());
        assertEquals(request.fechaHoraInicio(), response.fechaHoraInicio());
        assertEquals(request.duracionMinutos(), response.duracionMinutos());
        assertEquals(request.cupoMaximo(), response.cupoMaximo());
        assertTrue(response.activa());

        verify(claseRepository).save(any());
    }

    @Test
    void buscarPorId_cuandoIdExiste_devuelveDatosDelaClase() {
        // Arrange
        UUID id = UUID.randomUUID();
        Clase clase = crearClase();
        when(claseRepository.findById(id)).thenReturn(Optional.of(clase));

        // Act
        ClaseResponse response = claseService.buscarPorId(id);

        // Assert
        assertEquals(clase.getNombre(), response.nombre());
        assertEquals(clase.getInstructor(), response.instructor());
        assertEquals(clase.getFechaHoraInicio(), response.fechaHoraInicio());
        assertEquals(clase.getDuracionMinutos(), response.duracionMinutos());
        assertEquals(clase.getCupoMaximo(), response.cupoMaximo());
        assertTrue(response.activa());
    }

    @Test
    void buscarPorId_cuandoIdNoExiste_devuelveException() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(claseRepository.findById(id)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> claseService.buscarPorId(id));
    }

    @Test
    void listarProximas_cuandoHayClasesActivas_devuelveListaConSusDatos() {
        // Arrange
        Clase clase = crearClase();
        LocalDateTime ahora = fecha.minusDays(1);
        when(claseRepository.findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(ahora))
                .thenReturn(List.of(clase));

        // Act
        List<ClaseResponse> responses = claseService.listarProximas(ahora);

        // Assert
        assertEquals(1, responses.size());
        ClaseResponse response = responses.getFirst();
        assertEquals(clase.getNombre(), response.nombre());
        assertEquals(clase.getInstructor(), response.instructor());
        assertEquals(clase.getFechaHoraInicio(), response.fechaHoraInicio());
        assertEquals(clase.getDuracionMinutos(), response.duracionMinutos());
        assertEquals(clase.getCupoMaximo(), response.cupoMaximo());
        assertTrue(response.activa());
    }

    @Test
    void desactivar_cuandoExisteYEstaActiva_dejaActivoEnFalse() {
        // Arrange
        UUID id = UUID.randomUUID();
        Clase clase = crearClase();
        when(claseRepository.findById(id)).thenReturn(Optional.of(clase));

        // Act
        claseService.desactivar(id);

        // Assert
        assertFalse(clase.isActiva());
    }

    @Test
    void activar_cuandoExisteYEstaInactiva_dejaActivoEnTrue() {
        // Arrange
        UUID id = UUID.randomUUID();
        Clase clase = crearClase();
        clase.desactivar();
        when(claseRepository.findById(id)).thenReturn(Optional.of(clase));

        // Act
        claseService.activar(id);

        // Assert
        assertTrue(clase.isActiva());
    }
}