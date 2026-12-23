package com.guzman.api_gym.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.guzman.api_gym.dto.ReservaRequest;
import com.guzman.api_gym.dto.ReservaResponse;
import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.entity.EstadoReserva;
import com.guzman.api_gym.entity.Reserva;
import com.guzman.api_gym.entity.Socio;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.exception.ReglaNegocioException;
import com.guzman.api_gym.repository.ClaseRepository;
import com.guzman.api_gym.repository.ReservaRepository;
import com.guzman.api_gym.repository.SocioRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true) 
public class ReservaService {

    private static final List<EstadoReserva> ESTADOS_VIGENTES =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);

    private final ReservaRepository reservaRepository;
    private final SocioRepository socioRepository;
    private final ClaseRepository claseRepository;
    private final Clock clock;


    public ReservaService(ReservaRepository reservaRepository,SocioRepository socioRepository,
                            ClaseRepository claseRepository, Clock clock){
        this.reservaRepository = reservaRepository;
        this.socioRepository = socioRepository;
        this.claseRepository = claseRepository;
        this.clock = clock;
    }

    @Transactional
    public ReservaResponse crear(ReservaRequest request) {
        Socio socio = socioRepository.findById(request.socioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un socio con id " + request.socioId()));

        Clase clase = claseRepository.findById(request.claseId())
        .orElseThrow(() -> new RecursoNoEncontradoException(
                "No existe una clase con id " + request.claseId()));

        if(!socio.isActivo()){
            throw new ReglaNegocioException("El socio no se encuentra activo");
        }
        if(!clase.isActiva()){
            throw new ReglaNegocioException("La clase no se encuentra activa");
        }
       LocalDateTime ahora = LocalDateTime.now(clock);
        if (!clase.getFechaHoraInicio().isAfter(ahora)) {
            throw new ReglaNegocioException("La clase ya comenzó");
        }

        if (reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                request.socioId(), request.claseId(), ESTADOS_VIGENTES)) {
            throw new RecursoDuplicadoException ("El socio ya tiene una reserva vigente para esta clase");
        }

        Reserva reserva = new Reserva(socio, clase);
        return ReservaResponse.desde(reservaRepository.save(reserva));
    }


}