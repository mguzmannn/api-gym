package com.guzman.api_gym.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;

public class CalculadoraPenalizacionTest {
    private final CalculadoraPenalizacion calculadora = new CalculadoraPenalizacion(
        List.of(new SinPenalizacion(), new PenalizacionParcial(), new PenalizacionTotal()));

    private static final LocalDateTime INICIO = LocalDateTime.of(2027, 1, 10, 18, 0);

    private Socio socio;
    private Clase clase;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        socio = new Socio("Ana", "Gómez", "ana@mail.com", "12345678", "3431234567");
        clase = new Clase("Spinning", "Laura", INICIO, 60, 20);
        reserva = new Reserva(socio, clase);
    }
    
    @Test
    void calcular_confirmadaCon24HorasDeAnticipacion_devuelveCero() {
        reserva.confirmar(INICIO.minusHours(48));
        BigDecimal resultado = calculadora.calcular(reserva, INICIO.minusHours(24));

        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void calcular_confirmadaConMenos24HorasDeAnticipacion_devuelve2000() {
        reserva.confirmar(INICIO.minusHours(48));
        BigDecimal resultado = calculadora.calcular(reserva, INICIO.minusHours(24).plusMinutes(1));
        
        assertEquals(new BigDecimal("2000.00"), resultado);
    }

    @Test
    void calcular_confirmadaCon2HorasDeAnticipacion_devuelve2000(){
        reserva.confirmar(INICIO.minusHours(48));
        BigDecimal resultado = calculadora.calcular(reserva, INICIO.minusHours(2));

        assertEquals(new BigDecimal("2000.00"), resultado);
    }

    @Test
    void calcular_confirmadaConMenosDe2HorasDeAnticipacion_devuelve5000(){
        reserva.confirmar(INICIO.minusHours(48));
        BigDecimal resultado = calculadora.calcular(reserva, INICIO.minusHours(2).plusMinutes(1));

        assertEquals(new BigDecimal("5000.00"), resultado);
    }

    @Test
    void calcular_pendienteCon1horaDeAnticipacionDevuelveCero(){
        BigDecimal resultado = calculadora.calcular(reserva, INICIO.minusHours(1));

        assertEquals(BigDecimal.ZERO, resultado);
    }

    @Test
    void calcular_confirmadaConLaClaseYaEmpezada_devuelve5000() {
        reserva.confirmar(INICIO.minusDays(1));

        BigDecimal resultado = calculadora.calcular(reserva, INICIO.plusMinutes(10));

        assertEquals(0, new BigDecimal("5000.00").compareTo(resultado));
    }
}
