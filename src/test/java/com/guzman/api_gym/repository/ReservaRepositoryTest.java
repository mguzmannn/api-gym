package com.guzman.api_gym.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.guzman.api_gym.dto.ReservaResponse;
import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;

@DataJpaTest
class ReservaRepositoryTest {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Socio socio;
    private Clase clase;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        // Los "padres" (socio y clase) se guardan antes que la reserva por las claves foráneas
        socio = entityManager.persist(new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789"));
        clase = entityManager.persist(new Clase(
                "Spinning",
                "Laura Fernández",
                LocalDateTime.of(2026, 12, 20, 18, 0),
                60,
                20));
        reserva = entityManager.persistAndFlush(new Reserva(socio, clase));
    }

    @Test
    void guardarReservaNueva_alPersistir_asignaEstadoPendienteYFechaCreacion() {
        // Arrange: la reserva ya se guardó en setUp()
        entityManager.clear(); // vaciamos la caché para que findById lea de la base

        // Act
        Reserva encontrada = reservaRepository.findById(reserva.getId()).orElseThrow();

        // Assert
        assertEquals(EstadoReserva.PENDIENTE, encontrada.getEstado());
        assertNotNull(encontrada.getFechaCreacion());
    }

    @Test
    void existsBySocioIdAndClaseIdAndEstadoIn_cuandoTieneReservaVigente_devuelveTrue() {
        // Act
        boolean resultado = reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                socio.getId(), clase.getId(), List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA));

        // Assert
        assertTrue(resultado);
    }

    @Test
    void existsBySocioIdAndClaseIdAndEstadoIn_cuandoEstadoNoEstaEnLaLista_devuelveFalse() {
        // Arrange: la reserva de setUp() está PENDIENTE y solo buscamos CONFIRMADA

        // Act
        boolean resultado = reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                socio.getId(), clase.getId(), List.of(EstadoReserva.CONFIRMADA));

        // Assert
        assertFalse(resultado);
    }

    @Test
    void existsBySocioIdAndClaseIdAndEstadoIn_cuandoLaReservaFueCancelada_devuelveFalse() {
        // Arrange: cancelamos la reserva de setUp() y mandamos el UPDATE a la base
        reserva.cancelar(LocalDateTime.of(2026, 12, 19, 15, 0),BigDecimal.ZERO);
        entityManager.flush();

        // Act
        boolean resultado = reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                socio.getId(), clase.getId(), List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA));

        // Assert
        assertFalse(resultado);
    }

    @Test
    void countByClaseIdAndEstado_conDosReservasPendientes_devuelveDosParaPendienteYCeroParaConfirmada() {
        // Arrange: a la reserva de setUp() le sumamos otra de un segundo socio
        Socio otroSocio = entityManager.persist(new Socio("Pedro", "Lopez", "pedrolopez@example.com", "87654321", "987654321"));
        entityManager.persistAndFlush(new Reserva(otroSocio, clase));

        // Act
        long cantidadPendientes = reservaRepository.countByClaseIdAndEstado(clase.getId(), EstadoReserva.PENDIENTE);
        long cantidadConfirmadas = reservaRepository.countByClaseIdAndEstado(clase.getId(), EstadoReserva.CONFIRMADA);

        // Assert
        assertEquals(2L, cantidadPendientes);
        assertEquals(0L, cantidadConfirmadas);
    }

    @Test
    void findBySocioId_conReservasDeDosSocios_devuelveSoloLasDelSocioPedido() {
        // Arrange: a la reserva de setUp() le sumamos otra de un segundo socio
        Socio otroSocio = entityManager.persist(new Socio("Pedro", "Lopez", "pedrolopez@example.com", "87654321", "987654321"));
        entityManager.persistAndFlush(new Reserva(otroSocio, clase));

        // Act
        List<Reserva> resultados = reservaRepository.findBySocioId(socio.getId());

        // Assert
        assertEquals(1, resultados.size());
        assertEquals(reserva.getId(), resultados.getFirst().getId());
    }

    @Test
    void findBySocioId_traeLaClaseEnLaMismaConsulta() {
        // Arrange: vaciamos la caché para que lea de la base
        entityManager.clear();

        // Act:guarda en "resultados" las reservas del socio
        List<Reserva> resultados = reservaRepository.findBySocioId(socio.getId());

        // Assert
        assertEquals(1, resultados.size());
        assertTrue(Hibernate.isInitialized(resultados.getFirst().getClase()));
    }
}
