package com.guzman.api_gym.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;
import com.guzman.api_gym.exception.ReglaNegocioException;
import com.guzman.api_gym.repository.ClaseRepository;
import com.guzman.api_gym.repository.ReservaRepository;
import com.guzman.api_gym.repository.SocioRepository;

@SpringBootTest
class ReservaConcurrenciaTest {

    private static final int PEDIDOS = 10;

    @Autowired
    private ReservaService reservaService;
    @Autowired
    private ReservaRepository reservaRepository;
    @Autowired
    private SocioRepository socioRepository;
    @Autowired
    private ClaseRepository claseRepository;

    @AfterEach
    void limpiar() {
        reservaRepository.deleteAll();
        claseRepository.deleteAll();
        socioRepository.deleteAll();
    }

    @Test
    void confirmar_conPedidosSimultaneos_noSuperaElCupo() throws Exception {
        // Arrange: un solo lugar y 10 reservas pendientes
        Clase clase = claseRepository.save(
                new Clase("Spinning", "Laura", LocalDateTime.now().plusDays(2), 60, 1));

        List<Callable<Boolean>> pedidos = new ArrayList<>();
        for (int i = 0; i < PEDIDOS; i++) {
            Socio socio = socioRepository.save(
                    new Socio("Socio", "Prueba", "socio" + i + "@mail.com", "1000000" + i, null));
            UUID reservaId = reservaRepository.save(new Reserva(socio, clase)).getId();
            pedidos.add(() -> intentarConfirmar(reservaId));
        }

        // Act: los 10 pedidos a la vez
        int aceptados = 0;
        try (ExecutorService hilos = Executors.newFixedThreadPool(PEDIDOS)) {
            for (Future<Boolean> resultado : hilos.invokeAll(pedidos)) {
                if (resultado.get()) {
                    aceptados++;
                }
            }
        }

        // Assert
        assertEquals(1, aceptados);
        assertEquals(1, reservaRepository.countByClaseIdAndEstado(
                clase.getId(), EstadoReserva.CONFIRMADA));
    }

    private boolean intentarConfirmar(UUID reservaId) {
        try {
            reservaService.confirmar(reservaId);
            return true;
        } catch (ReglaNegocioException sinCupo) {
            return false;
        }
    }
}