package com.guzman.api_gym.repository;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<Reserva,UUID>{
    long countByClaseIdAndEstado(UUID claseId, EstadoReserva estado);
    boolean existsBySocioIdAndClaseIdAndEstadoIn(UUID socioId, UUID claseId, Collection<EstadoReserva> estados);
    @EntityGraph(attributePaths = "clase")
    List<Reserva> findBySocioId(UUID socioId);
    List<Reserva> findByClaseId(UUID claseId);
}
