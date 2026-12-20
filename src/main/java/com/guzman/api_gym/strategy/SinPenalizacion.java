package com.guzman.api_gym.strategy;

import java.math.BigDecimal;
import java.time.Duration;

import org.springframework.stereotype.Component;

@Component
public class SinPenalizacion implements PenalizacionStrategy{
    
    private static final Duration MINIMO = Duration.ofHours(24);
    private static final BigDecimal MONTO = BigDecimal.ZERO;

    @Override
    public boolean aplica(Duration anticipacion){
        return anticipacion.compareTo(MINIMO) >= 0;
    }

    @Override
    public BigDecimal calcular(){
        return MONTO;
    }
}
