package com.guzman.api_gym.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.guzman.api_gym.entity.Socio;

public interface SocioRepository extends JpaRepository<Socio, UUID> {
    boolean existsByDni(String dni);
    boolean existsByEmail(String email);
    List<Socio> findByActivoTrue();
}
