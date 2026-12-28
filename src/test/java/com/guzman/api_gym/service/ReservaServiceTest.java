package com.guzman.api_gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.guzman.api_gym.dto.ReservaRequest;
import com.guzman.api_gym.dto.ReservaResponse;
import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.exception.ReglaNegocioException;
import com.guzman.api_gym.exception.TransicionInvalidaException;
import com.guzman.api_gym.repository.ClaseRepository;
import com.guzman.api_gym.repository.ReservaRepository;
import com.guzman.api_gym.repository.SocioRepository;
import com.guzman.api_gym.strategy.CalculadoraPenalizacion;
import com.guzman.api_gym.strategy.PenalizacionParcial;
import com.guzman.api_gym.strategy.PenalizacionTotal;
import com.guzman.api_gym.strategy.SinPenalizacion;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final LocalDateTime AHORA = LocalDateTime.of(2027, 1, 10, 12, 0);

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private SocioRepository socioRepository;
    @Mock
    private ClaseRepository claseRepository;

    private ReservaService reservaService;

    private final UUID socioId = UUID.randomUUID();
    private final UUID claseId = UUID.randomUUID();
    private final UUID reservaId = UUID.randomUUID();
    private final ReservaRequest request = new ReservaRequest(socioId, claseId);

    private Socio socio;
    private Clase clase;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        Clock relojDetenido = Clock.fixed(AHORA.atZone(ZONA).toInstant(), ZONA);
        CalculadoraPenalizacion calculadora = new CalculadoraPenalizacion(
                List.of(new SinPenalizacion(), new PenalizacionParcial(), new PenalizacionTotal()));

        reservaService = new ReservaService(
                reservaRepository, socioRepository, claseRepository, calculadora, relojDetenido);

        socio = new Socio("Ana", "Gómez", "ana@mail.com", "12345678", "3431234567");
        clase = new Clase("Spinning", "Laura Fernández", AHORA.plusHours(6), 60, 20);
        ReflectionTestUtils.setField(socio, "id", socioId);
        ReflectionTestUtils.setField(clase, "id", claseId);
        reserva = new Reserva(socio, clase);
    }

    @Test
    void confirmar_cuandoNoHayCupo_lanzaExcepcionYSiguePendiente() {
        // Arrange: el cupo es 20 y ya hay 20 confirmadas
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));
        when(claseRepository.buscarPorIdConBloqueo(claseId)).thenReturn(Optional.of(clase));
        when(reservaRepository.countByClaseIdAndEstado(claseId, EstadoReserva.CONFIRMADA))
                .thenReturn(20L);

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> reservaService.confirmar(reservaId));

        // Assert: la reserva no cambió
        assertEquals(EstadoReserva.PENDIENTE, reserva.getEstado());
    }

    @Test
    void crear_cuandoDatosSonValidos_guardaReservaPendienteYDevuelveSusDatos() {
        // Arrange
        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.of(clase));
        when(reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                eq(socioId), eq(claseId), anyList()))
                .thenReturn(false);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ReservaResponse response = reservaService.crear(request);

        // Assert
        assertEquals(EstadoReserva.PENDIENTE, response.estado());
        assertEquals(socioId, response.socioId());
        assertEquals(claseId, response.claseId());
        verify(reservaRepository).save(any(Reserva.class));
    }

    @Test
    void crear_cuandoSocioNoExiste_lanzaExcepcionYNoGuarda() {
        // Arrange
        when(socioRepository.findById(socioId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> reservaService.crear(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_cuandoClaseNoExiste_lanzaExcepcionYNoGuarda() {
        // Arrange
        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> reservaService.crear(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_cuandoElSocioEstaInactivo_lanzaExcepcionYNoGuarda() {
        // Arrange: el socio existe, pero está dado de baja
        socio.darDeBaja();
        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.of(clase));

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> reservaService.crear(request));

        // Assert
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_cuandoLaClaseEstaInactiva_lanzaExcepcionYNoGuarda() {
        // Arrange
        clase.desactivar();
        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.of(clase));

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> reservaService.crear(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_cuandoLaClaseEstaEmpezada_lanzaExcepcionYNoGuarda() {
        // Arrange
        Clase claseEmpezada = new Clase("Spinning", "Laura Fernández", AHORA.minusMinutes(10), 60, 20);
        ReflectionTestUtils.setField(claseEmpezada, "id", claseId);

        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.of(claseEmpezada));

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> reservaService.crear(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void crear_cuandoElSocioTieneReservaVigente_lanzaExcepcionYNoGuarda() {
        // Arrange
        when(socioRepository.findById(socioId)).thenReturn(Optional.of(socio));
        when(claseRepository.findById(claseId)).thenReturn(Optional.of(clase));
        when(reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                socioId, claseId, List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA)))
                .thenReturn(true);

        // Act + Assert
        assertThrows(RecursoDuplicadoException.class, () -> reservaService.crear(request));
        verify(reservaRepository, never()).save(any());
    }

    @Test
    void confirmar_cuandoHayCupo_quedaConfirmada() {
        // Arrange
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));
        when(claseRepository.buscarPorIdConBloqueo(claseId)).thenReturn(Optional.of(clase));
        when(reservaRepository.countByClaseIdAndEstado(claseId, EstadoReserva.CONFIRMADA))
                .thenReturn(19L);

        // Act
        ReservaResponse response = reservaService.confirmar(reservaId);

        // Assert
        assertEquals(EstadoReserva.CONFIRMADA, response.estado());
        assertEquals(AHORA, response.fechaConfirmacion());
    }

    @Test
    void confirmar_cuandoLaClaseYaEmpezo_lanzaExcepcionYSiguePendiente() {
        // Arrange
        Clase claseEmpezada = new Clase("Spinning", "Laura Fernández", AHORA.minusMinutes(10), 60, 20);
        ReflectionTestUtils.setField(claseEmpezada, "id", claseId);
        Reserva reservaClaseEmpezada = new Reserva(socio, claseEmpezada);

        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reservaClaseEmpezada));
        when(claseRepository.buscarPorIdConBloqueo(claseId)).thenReturn(Optional.of(claseEmpezada));

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> reservaService.confirmar(reservaId));
        assertEquals(EstadoReserva.PENDIENTE, reservaClaseEmpezada.getEstado());
    }

    @Test
    void cancelar_cuandoEstaConfirmada_aplicaPenalizacion() {
        // Arrange
        reserva.confirmar(AHORA.minusDays(1));
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));

        // Act
        ReservaResponse response = reservaService.cancelar(reservaId);

        // Assert
        assertEquals(EstadoReserva.CANCELADA, response.estado());
        assertEquals(AHORA, response.fechaCancelacion());
        assertEquals(0, new BigDecimal("2000.00").compareTo(response.penalizacionAplicada()));
    }

    @Test
    void cancelar_cuandoEstaPendiente_noAplicaPenalizacion() {
        // Arrange
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));

        // Act + Assert
        ReservaResponse response = reservaService.cancelar(reservaId);

        assertEquals(EstadoReserva.CANCELADA, response.estado());
        assertEquals(0, BigDecimal.ZERO.compareTo(response.penalizacionAplicada()));
    }

    @Test
    void cancelar_cuandoYaEstaCancelada_lanzaExcepcion() {
        // Arrange
        reserva.cancelar(AHORA, BigDecimal.ZERO);
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));

        // Act + Assert
        assertThrows(TransicionInvalidaException.class, () -> reservaService.cancelar(reservaId));
    }

    @Test
    void buscarPorId_cuandoExiste_devuelveLaReserva() {
        // Arrange
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.of(reserva));

        // Act
        ReservaResponse response = reservaService.buscarPorId(reservaId);

        // Assert
        assertEquals(socioId, response.socioId());
        assertEquals(claseId, response.claseId());
        assertEquals(clase.getNombre(), response.claseNombre());
        assertEquals(clase.getFechaHoraInicio(), response.fechaHoraInicio());
        assertEquals(EstadoReserva.PENDIENTE, response.estado());
    }

    @Test
    void buscarPorId_cuandoNoExiste_lanzaExcepcion() {
        // Arrange
        when(reservaRepository.findById(reservaId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> reservaService.buscarPorId(reservaId));
    }

    @Test
    void listarPorSocio_cuandoExiste_devuelveSusReservas() {
        // Arrange
        when(socioRepository.existsById(socioId)).thenReturn(true);
        when(reservaRepository.findBySocioId(socioId)).thenReturn(List.of(reserva));

        // Act
        List<ReservaResponse> responses = reservaService.listarPorSocio(socioId);

        // Assert
        assertEquals(1, responses.size());
        ReservaResponse response = responses.getFirst();
        assertEquals(socioId, response.socioId());
        assertEquals(claseId, response.claseId());
        assertEquals(clase.getNombre(), response.claseNombre());
        assertEquals(clase.getFechaHoraInicio(), response.fechaHoraInicio());
        assertEquals(EstadoReserva.PENDIENTE, response.estado());
    }

    @Test
    void listarPorSocio_cuandoNoExiste_lanzaExcepcion() {
        // Arrange
        when(socioRepository.existsById(socioId)).thenReturn(false);

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> reservaService.listarPorSocio(socioId));
    }
}