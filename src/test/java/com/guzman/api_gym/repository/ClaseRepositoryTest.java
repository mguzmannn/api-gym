package com.guzman.api_gym.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.guzman.api_gym.entity.Clase;

@DataJpaTest
class ClaseRepositoryTest {

    @Autowired
    private ClaseRepository claseRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findByActivaTrue_cuandoHayActivasEInactivas_devuelveSoloLaActiva() {
        // Arrange
        Clase activa = entityManager.persist(new Clase(
                "Spinning",
                "Laura Fernández",
                LocalDateTime.of(2026, 12, 20, 18, 0),
                60,
                20));

        Clase inactiva = entityManager.persist(new Clase(
                "Yoga",
                "Martín Gómez",
                LocalDateTime.of(2026, 12, 21, 10, 30),
                75,
                15));

        inactiva.desactivar();
        entityManager.flush();

        // Act
        List<Clase> listaClases = claseRepository.findByActivaTrue();

        // Assert
        assertEquals(1, listaClases.size()); // verifico que devuelva un único elemento
        assertEquals(activa.getId(), listaClases.getFirst().getId()); // y que sea la clase activa
    }

    @Test
    void findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc_filtraPasadasYOrdenaPorHorario() {
        // Arrange
        LocalDateTime ahora = LocalDateTime.of(2027, 1, 10, 12, 0);

        Clase pasada = new Clase("Pilates", "Sofía Ruiz", ahora.minusDays(1), 60, 15);
        Clase futuraLejana = new Clase("Yoga", "Martín Gómez", ahora.plusDays(5), 60, 15);
        Clase futuraProxima = new Clase("Spinning", "Laura Fernández", ahora.plusDays(2), 60, 20);

        // Guardamos la más lejana PRIMERO a propósito para forzar el OrderBy
        entityManager.persist(pasada);
        entityManager.persist(futuraLejana);
        entityManager.persist(futuraProxima);
        entityManager.flush();

        // Act
        List<Clase> resultado = claseRepository
                .findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(ahora);

        // Assert
        // 1- Deben volver exactamente 2 clases (la pasada no)
        assertEquals(2, resultado.size());

        // 2- La primera de la lista debe ser la del 12 de enero (futuraProxima)
        assertEquals(futuraProxima.getId(), resultado.get(0).getId());

        // 3- La segunda debe ser la del 15 de enero (futuraLejana)
        assertEquals(futuraLejana.getId(), resultado.get(1).getId());
    }
}
