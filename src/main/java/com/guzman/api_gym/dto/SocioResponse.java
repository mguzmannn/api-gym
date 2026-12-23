package com.guzman.api_gym.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.guzman.api_gym.entity.Socio;

public record SocioResponse( 
    UUID id,
    String nombre,
    String apellido,
    String email,
    String telefono,
    String dni,
    LocalDateTime fechaAlta,
    boolean activo
){
    public static SocioResponse desde(Socio socio) {
    return new SocioResponse(
        socio.getId(),
        socio.getNombre(),
        socio.getApellido(),
        socio.getEmail(),
        socio.getTelefono(),
        socio.getDni(),
        socio.getFechaAlta(),
        socio.isActivo()
        );
    }
}

