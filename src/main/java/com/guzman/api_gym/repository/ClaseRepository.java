package com.guzman.api_gym.repository;
import com.guzman.api_gym.entity.Clase;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ClaseRepository extends JpaRepository<Clase, UUID> {
    List<Clase> findByActivaTrue();
    List<Clase> findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(LocalDateTime ahora);
    boolean existsByNombreAndFechaHoraInicioAndActivaTrue(String nombre, LocalDateTime fechaHoraInicio);
    boolean existsByInstructorAndFechaHoraInicioAndActivaTrue(String instructor, LocalDateTime fechaHoraInicio);
}
