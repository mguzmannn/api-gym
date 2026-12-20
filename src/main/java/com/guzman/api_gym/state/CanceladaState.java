package com.guzman.api_gym.state;

import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.exception.TransicionInvalidaException;

public class CanceladaState implements ReservaState{
    @Override
    public EstadoReserva confirmar(){
        throw new TransicionInvalidaException("Una reserva cancelada no puede ser confirmada");
    }

    @Override
    public EstadoReserva cancelar(){
        throw new TransicionInvalidaException("La reserva ya esta cancelada");
    }

    @Override
    public boolean penalizaAlCancelar(){
        return false;
    }
}
