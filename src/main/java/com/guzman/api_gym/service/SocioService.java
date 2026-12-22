package com.guzman.api_gym.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.guzman.api_gym.dto.SocioRequest;
import com.guzman.api_gym.dto.SocioResponse;
import com.guzman.api_gym.entity.Socio;
import com.guzman.api_gym.exception.RecursoDuplicadoException;
import com.guzman.api_gym.exception.RecursoNoEncontradoException;
import com.guzman.api_gym.repository.SocioRepository;

@Service
@Transactional(readOnly = true)
public class SocioService {

    private final SocioRepository socioRepository;

    public SocioService(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
    }

    @Transactional
    public SocioResponse crear(SocioRequest request) {
        // 1. Revisar que no esté inscripto
        if (socioRepository.existsByDni(request.dni())) {
            throw new RecursoDuplicadoException("Ya existe un socio con ese DNI");
        }
        if (socioRepository.existsByEmail(request.email())) {
            throw new RecursoDuplicadoException("Ya existe un socio con ese email");
        }

        // 2. Pasar los datos de la ficha a un Socio
        Socio socio = new Socio(
                request.nombre(),
                request.apellido(),
                request.email(),
                request.dni(),
                request.telefono());

        // 3. Guardarlo y devolver el carnet
        return SocioResponse.desde(socioRepository.save(socio));
    }

    private Socio obtenerSocio(UUID id) {
        return socioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio con id " + id));
    }

    public SocioResponse buscarPorId(UUID id){
        return SocioResponse.desde(obtenerSocio(id));
    }

    public List<SocioResponse> listarActivos(){
        return socioRepository.findByActivoTrue().stream().map(SocioResponse::desde).toList();
    }

    @Transactional
    public void darDeBaja(UUID id){
        obtenerSocio(id).darDeBaja();
    }

    @Transactional
    public void reactivar(UUID id){
        obtenerSocio(id).reactivar();
    }

}