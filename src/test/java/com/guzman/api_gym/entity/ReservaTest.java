package com.guzman.api_gym.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.guzman.api_gym.exception.TransicionInvalidaException;

class ReservaTest {

    // Fechas fijas y distintas entre sí: si el código las confunde, el test falla siempre
    private static final LocalDateTime FECHA_CONFIRMACION = LocalDateTime.of(2026, 12, 19, 10, 0);
    private static final LocalDateTime FECHA_CANCELACION = LocalDateTime.of(2026, 12, 19, 15, 0);

    private Socio socio;
    private Clase clase;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        socio = new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789");
        clase = new Clase(
                "Spinning",
                "Laura Fernández",
                LocalDateTime.of(2026, 12, 20, 18, 0),
                60,
                20);
        reserva = new Reserva(socio, clase);
    }

    @Test
    void confirmar_cuandoEstaPendiente_pasaAConfirmadaYGuardaLaFecha() {
        // Act
        reserva.confirmar(FECHA_CONFIRMACION);

        // Assert
        assertEquals(EstadoReserva.CONFIRMADA, reserva.getEstado());
        assertEquals(FECHA_CONFIRMACION, reserva.getFechaConfirmacion());
        assertNull(reserva.getFechaCancelacion());
    }

    @Test
    void cancelar_cuandoEstaPendiente_pasaACanceladaYGuardaSoloFechaCancelacion() {
        // Act
        reserva.cancelar(FECHA_CANCELACION,BigDecimal.ZERO);

        // Assert
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
        assertEquals(FECHA_CANCELACION, reserva.getFechaCancelacion());
        assertNull(reserva.getFechaConfirmacion()); // nunca se confirmó
    }

    @Test
    void cancelar_cuandoEstaConfirmada_pasaACanceladaYConservaFechaConfirmacion() {
        // Arrange
        reserva.confirmar(FECHA_CONFIRMACION);

        // Act
        reserva.cancelar(FECHA_CANCELACION,new BigDecimal("2000.00"));

        // Assert
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
        assertEquals(FECHA_CONFIRMACION, reserva.getFechaConfirmacion());
        assertEquals(FECHA_CANCELACION, reserva.getFechaCancelacion());
        assertEquals(new BigDecimal("2000.00"), reserva.getPenalizacionAplicada());
    }

    @Test
    void confirmar_cuandoYaEstaConfirmada_lanzaExcepcion() {
        // Arrange
        reserva.confirmar(FECHA_CONFIRMACION);

        // Act + Assert
        assertThrows(TransicionInvalidaException.class, () -> reserva.confirmar(FECHA_CONFIRMACION));
    }

    @Test
    void confirmar_cuandoEstaCancelada_lanzaExcepcion() {
        // Arrange
        reserva.cancelar(FECHA_CANCELACION,BigDecimal.ZERO);

        // Act + Assert
        assertThrows(TransicionInvalidaException.class, () -> reserva.confirmar(FECHA_CONFIRMACION));
    }

    @Test
    void cancelar_cuandoYaEstaCancelada_lanzaExcepcion() {
        // Arrange
        reserva.cancelar(FECHA_CANCELACION,BigDecimal.ZERO);

        // Act + Assert
        assertThrows(TransicionInvalidaException.class, () -> reserva.cancelar(FECHA_CANCELACION,BigDecimal.ZERO));
    }
}
