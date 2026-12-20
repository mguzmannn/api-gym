package com.guzman.api_gym.strategy;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.guzman.api_gym.entity.Reserva;

@Component
public class CalculadoraPenalizacion {
    private final List<PenalizacionStrategy> estrategias;

    public CalculadoraPenalizacion(List<PenalizacionStrategy> estrategias) {
        this.estrategias = estrategias;
    }

    public BigDecimal calcular(Reserva reserva, LocalDateTime ahora) {
        if (!reserva.getEstado().getState().penalizaAlCancelar()) {
            return BigDecimal.ZERO;
        }

        Duration anticipacion = Duration.between(ahora, reserva.getClase().getFechaHoraInicio());

        return estrategias.stream()
        .filter(e -> e.aplica(anticipacion))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("No se encontró una estrategia aplicable"))
        .calcular();
    }
}
