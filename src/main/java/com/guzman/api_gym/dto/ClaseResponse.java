package com.guzman.api_gym.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.guzman.api_gym.entity.Clase;

public record ClaseResponse (
    UUID id,
    String nombre,
    String instructor,
    LocalDateTime fechaHoraInicio,
    Integer duracionMinutos,
    Integer cupoMaximo,
    boolean activa
){
    public static ClaseResponse desde(Clase clase){
        return new ClaseResponse(
            clase.getId(),
            clase.getNombre(),
            clase.getInstructor(), 
            clase.getFechaHoraInicio(), 
            clase.getDuracionMinutos(), 
            clase.getCupoMaximo(),
            clase.isActiva()
        );
    }
}
