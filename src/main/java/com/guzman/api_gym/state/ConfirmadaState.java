package com.guzman.api_gym.state;

import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.exception.TransicionInvalidaException;

public class ConfirmadaState implements ReservaState{
    @Override
    public EstadoReserva confirmar() {
        throw new TransicionInvalidaException("La reserva ya está confirmada");
    }

    @Override
    public EstadoReserva cancelar(){
        return EstadoReserva.CANCELADA;
    }

    @Override
    public boolean penalizaAlCancelar(){
        return true;
    }
}
