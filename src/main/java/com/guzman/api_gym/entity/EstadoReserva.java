package com.guzman.api_gym.entity;

import com.guzman.api_gym.state.*;


public enum EstadoReserva {

    PENDIENTE(new PendienteState()),
    CONFIRMADA(new ConfirmadaState()),
    CANCELADA(new CanceladaState());

    private final ReservaState state;

    EstadoReserva(ReservaState state) {
        this.state = state;
    }

    public ReservaState getState() {
        return state;
    }

}