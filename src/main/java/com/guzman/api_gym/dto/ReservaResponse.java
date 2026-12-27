package com.guzman.api_gym.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;

public record ReservaResponse(
    UUID id,
    UUID socioId,
    UUID claseId,
    String claseNombre,
    LocalDateTime fechaHoraInicio,
    EstadoReserva estado,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaConfirmacion,
    LocalDateTime fechaCancelacion,
    BigDecimal penalizacionAplicada
) {
    public static ReservaResponse desde(Reserva reserva) {
        Clase clase = reserva.getClase();
        Socio socio = reserva.getSocio();

        return new ReservaResponse(
            reserva.getId(),
            socio.getId(),
            clase.getId(),
            clase.getNombre(),
            clase.getFechaHoraInicio(),
            reserva.getEstado(),
            reserva.getFechaCreacion(),
            reserva.getFechaConfirmacion(),
            reserva.getFechaCancelacion(),
            reserva.getPenalizacionAplicada()
        );
    }
}