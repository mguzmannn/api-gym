package com.guzman.api_gym.state;

import com.guzman.api_gym.entity.EstadoReserva;

public class PendienteState implements ReservaState{
    @Override
    public EstadoReserva confirmar(){
        return EstadoReserva.CONFIRMADA;
    }

    @Override
    public EstadoReserva cancelar(){
        return EstadoReserva.CANCELADA;
    }

    @Override
    public boolean penalizaAlCancelar(){
        return false;
    }
}
