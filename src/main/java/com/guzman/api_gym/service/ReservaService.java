package com.guzman.api_gym.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.guzman.api_gym.strategy.CalculadoraPenalizacion;

@Service
@Transactional(readOnly = true)
public class ReservaService {

    private static final List<EstadoReserva> ESTADOS_VIGENTES =
            List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);

    private final ReservaRepository reservaRepository;
    private final SocioRepository socioRepository;
    private final ClaseRepository claseRepository;
    private final Clock clock;
    private final CalculadoraPenalizacion calculadoraPenalizacion;

    public ReservaService(
            ReservaRepository reservaRepository,
            SocioRepository socioRepository,
            ClaseRepository claseRepository,
            CalculadoraPenalizacion calculadoraPenalizacion,
            Clock clock) {
        this.reservaRepository = reservaRepository;
        this.socioRepository = socioRepository;
        this.claseRepository = claseRepository;
        this.calculadoraPenalizacion = calculadoraPenalizacion;
        this.clock = clock;
    }

    private void validarClaseDisponible(Clase clase, LocalDateTime ahora) {
        if (!clase.isActiva()) {
            throw new ReglaNegocioException("La clase no se encuentra activa");
        }
        if (!clase.getFechaHoraInicio().isAfter(ahora)) {
            throw new ReglaNegocioException("La clase ya comenzó");
        }
    }

    private Reserva obtenerReserva(UUID id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una reserva con ese id"));
    }

    @Transactional
    public ReservaResponse crear(ReservaRequest request) {
        Socio socio = socioRepository.findById(request.socioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un socio con id " + request.socioId()));

        Clase clase = claseRepository.findById(request.claseId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una clase con id " + request.claseId()));

        if (!socio.isActivo()) {
            throw new ReglaNegocioException("El socio no se encuentra activo");
        }

        validarClaseDisponible(clase, LocalDateTime.now(clock));
        if (reservaRepository.existsBySocioIdAndClaseIdAndEstadoIn(
                request.socioId(), request.claseId(), ESTADOS_VIGENTES)) {
            throw new RecursoDuplicadoException("El socio ya tiene una reserva vigente para esta clase");
        }

        Reserva reserva = new Reserva(socio, clase);
        return ReservaResponse.desde(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaResponse confirmar(UUID id) {
        Reserva reserva = obtenerReserva(id);
        UUID claseId = reserva.getClase().getId();
        Clase clase = claseRepository.buscarPorIdConBloqueo(claseId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una clase con id " + claseId));
        LocalDateTime ahora = LocalDateTime.now(clock);

        validarClaseDisponible(clase, ahora);

        long confirmadas = reservaRepository.countByClaseIdAndEstado(
                clase.getId(), EstadoReserva.CONFIRMADA);
        if (confirmadas >= clase.getCupoMaximo()) {
            throw new ReglaNegocioException("La clase no tiene cupo disponible");
        }

        reserva.confirmar(ahora);
        return ReservaResponse.desde(reserva);
    }

    @Transactional
    public ReservaResponse cancelar(UUID id) {
        Reserva reserva = obtenerReserva(id);
        LocalDateTime ahora = LocalDateTime.now(clock);

        BigDecimal penalizacion = calculadoraPenalizacion.calcular(reserva, ahora);
        reserva.cancelar(ahora, penalizacion);

        return ReservaResponse.desde(reserva);
    }

    public ReservaResponse buscarPorId(UUID id) {
        Reserva reserva = obtenerReserva(id);
        return ReservaResponse.desde(reserva);
    }

    public List<ReservaResponse> listarPorSocio(UUID socioId) {
        if (!socioRepository.existsById(socioId)) {
            throw new RecursoNoEncontradoException("No existe un socio con ese id");
        }
        return reservaRepository.findBySocioId(socioId)
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }
}