package com.guzman.api_gym.strategy;

import java.math.BigDecimal;
import java.time.Duration;

import org.springframework.stereotype.Component;

@Component
public class PenalizacionParcial implements PenalizacionStrategy {
    private static final Duration MINIMO = Duration.ofHours(2);
    private static final Duration MAXIMO = Duration.ofHours(24);
    private static final BigDecimal MONTO = new BigDecimal("2000.00");

    @Override
    public boolean aplica(Duration anticipacion) {
        return anticipacion.compareTo(MINIMO) >= 0
                && anticipacion.compareTo(MAXIMO) < 0;
    }

    @Override
    public BigDecimal calcular() {
        return MONTO;
    }
}
