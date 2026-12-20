package com.guzman.api_gym.state;

import com.guzman.api_gym.entity.EstadoReserva;

public interface ReservaState {
    EstadoReserva confirmar();
    EstadoReserva cancelar();
    boolean penalizaAlCancelar();
}
