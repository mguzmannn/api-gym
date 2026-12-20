package com.guzman.api_gym.strategy;

import java.math.BigDecimal;
import java.time.Duration;

import org.springframework.stereotype.Component;

@Component
public class PenalizacionTotal implements PenalizacionStrategy{
    private static final Duration MAXIMO = Duration.ofHours(2); 
    private static final BigDecimal MONTO = new BigDecimal("5000.00");

    @Override
    public boolean aplica(Duration anticipacion){
        return anticipacion.compareTo(MAXIMO) < 0 ;
    }

    @Override
    public BigDecimal calcular(){
        return MONTO;
    }
}
