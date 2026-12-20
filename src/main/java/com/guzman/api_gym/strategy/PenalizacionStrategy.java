package com.guzman.api_gym.strategy;

import java.math.BigDecimal;
import java.time.Duration;

public interface PenalizacionStrategy {
    boolean aplica(Duration anticipacion);
    BigDecimal calcular();
}
