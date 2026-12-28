package com.guzman.api_gym.repository;
import com.guzman.api_gym.entity.Clase;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClaseRepository extends JpaRepository<Clase, UUID> {
    List<Clase> findByActivaTrue();
    List<Clase> findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(LocalDateTime ahora);
    boolean existsByNombreAndFechaHoraInicioAndActivaTrue(String nombre, LocalDateTime fechaHoraInicio);
    boolean existsByInstructorAndFechaHoraInicioAndActivaTrue(String instructor, LocalDateTime fechaHoraInicio);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Clase c where c.id = :id")
    Optional<Clase> buscarPorIdConBloqueo(UUID id);
}
