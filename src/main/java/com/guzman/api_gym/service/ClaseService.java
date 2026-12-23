package com.guzman.api_gym.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.guzman.api_gym.dto.ClaseRequest;
import com.guzman.api_gym.dto.ClaseResponse;
import com.guzman.api_gym.entity.Clase;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.repository.ClaseRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClaseService {
    private final ClaseRepository claseRepository;

    public ClaseService(ClaseRepository claseRepository) {
        this.claseRepository = claseRepository;
    }

    @Transactional
    public ClaseResponse crear(ClaseRequest request){
        if(claseRepository.existsByNombreAndFechaHoraInicioAndActivaTrue(request.nombre(),request.fechaHoraInicio())){
            throw new RecursoDuplicadoException("Ya existe una clase en ese horario y con ese nombre");
        }
        if(claseRepository.existsByInstructorAndFechaHoraInicioAndActivaTrue(request.instructor(), request.fechaHoraInicio())){
            throw new RecursoDuplicadoException("Ya existe una clase en ese horario y con ese instructor");
        }

        Clase clase = new Clase(
            request.nombre(), 
            request.instructor(), 
            request.fechaHoraInicio(), 
            request.duracionMinutos(), 
            request.cupoMaximo());

        return ClaseResponse.desde(claseRepository.save(clase));
    }

    private Clase obtenerClase(UUID id){
        return claseRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("No existe una clase con ese id"));
    }

    public ClaseResponse buscarPorId(UUID id){
        Clase clase = obtenerClase(id);
        return ClaseResponse.desde(clase);
    }

    public List<ClaseResponse> listarProximas(LocalDateTime ahora){
        return claseRepository.findByActivaTrueAndFechaHoraInicioAfterOrderByFechaHoraInicioAsc(ahora).
                stream().
                map(ClaseResponse::desde).toList();
    }

    @Transactional
    public void desactivar(UUID id){
        obtenerClase(id).desactivar();
    }

    @Transactional
    public void activar(UUID id){
        obtenerClase(id).activar();
    }
}
