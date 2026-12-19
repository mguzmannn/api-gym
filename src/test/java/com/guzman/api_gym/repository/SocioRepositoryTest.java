package com.guzman.api_gym.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.guzman.api_gym.entity.Socio;

@DataJpaTest
class SocioRepositoryTest {

    @Autowired
    private SocioRepository socioRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void existsByDni_cuandoExiste_devuelveTrue() {
        // Arrange
        entityManager.persistAndFlush(new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789"));

        // Act
        boolean existe = socioRepository.existsByDni("12345678");

        // Assert
        assertTrue(existe);
    }

    @Test
    void existsByDni_cuandoNoExiste_devuelveFalse() {
        // Arrange (no guardamos ningún socio en H2)
        String dniInexistente = "99999999";

        // Act
        boolean existe = socioRepository.existsByDni(dniInexistente);

        // Assert
        assertFalse(existe);
    }

    @Test
    void existsByEmail_cuandoExiste_devuelveTrue() {
        // Arrange
        String emailExistente = "juanperez@example.com";
        entityManager.persistAndFlush(new Socio("Juan", "Perez", emailExistente, "12345678", "123456789"));

        // Act
        boolean existe = socioRepository.existsByEmail(emailExistente);

        // Assert
        assertTrue(existe);
    }

    @Test
    void existsByEmail_cuandoNoExiste_devuelveFalse() {
        // Arrange (no guardamos ningún socio en H2)
        String emailInexistente = "juanperez@example.com";

        // Act
        boolean existe = socioRepository.existsByEmail(emailInexistente);

        // Assert
        assertFalse(existe);
    }

    @Test
    void findByActivoTrue_cuandoHaySociosActivosEInactivos_devuelveSoloActivos() {
        // Arrange
        Socio activo = entityManager.persist(new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789"));
        Socio inactivo = entityManager.persist(new Socio("Pedro", "Lopez", "pedrolopez@example.com", "87654321", "987654321"));

        // 'inactivo' ya está gestionado por Hibernate: no hace falta llamar a save().
        // Al hacer flush, el dirty checking detecta el cambio y genera el UPDATE solo.
        inactivo.darDeBaja();
        entityManager.flush();

        // Act
        List<Socio> sociosActivos = socioRepository.findByActivoTrue();

        // Assert
        assertEquals(1, sociosActivos.size());
        assertEquals(activo.getId(), sociosActivos.getFirst().getId());
    }

    @Test
    void guardarSocioNuevo_ejecutaPrePersist_asignaFechaAltaYActivo() {
        // Arrange
        Socio socio = new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789");

        // Act
        Socio guardado = socioRepository.saveAndFlush(socio);
        entityManager.clear(); // vaciamos la caché para que findById lea de la base

        Socio encontrado = socioRepository.findById(guardado.getId()).orElseThrow();

        // Assert
        assertNotNull(encontrado.getFechaAlta());
        assertTrue(encontrado.isActivo());
    }

    @Test
    void saveAndFlush_cuandoDniYaExiste_lanzaDataIntegrityViolation() {
        // Arrange: el primer socio queda escrito en la base
        entityManager.persistAndFlush(new Socio("Juan", "Perez", "juanperez@example.com", "12345678", "123456789"));
        Socio conDniRepetido = new Socio("Pedro", "Lopez", "pedrolopez@example.com", "12345678", "987654321");

        // Act + Assert: solo la operación que debe fallar va dentro del lambda
        assertThrows(DataIntegrityViolationException.class,
                () -> socioRepository.saveAndFlush(conDniRepetido));
    }
}
