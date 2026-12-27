package com.guzman.api_gym.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.guzman.api_gym.dto.SocioRequest;
import com.guzman.api_gym.dto.SocioResponse;
import com.guzman.api_gym.service.SocioService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/socios")
public class SocioController {

    private final SocioService socioService;

    public SocioController(SocioService socioService) {
        this.socioService = socioService;
    }

    @PostMapping
    public ResponseEntity<SocioResponse> crear(@Valid @RequestBody SocioRequest request) {
        SocioResponse socio = socioService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/socios/" + socio.id()))
                .body(socio);
    }

    @PatchMapping("/{id}/baja")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void darDeBaja(@PathVariable UUID id) {
        socioService.darDeBaja(id);
    }

    @GetMapping("/{id}")
    public SocioResponse buscarPorId(@PathVariable UUID id){
        return socioService.buscarPorId(id);
    }

    @GetMapping
    public List<SocioResponse> listarActivos(){
        return socioService.listarActivos();
    }

    @PatchMapping("/{id}/reactivacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivar(@PathVariable UUID id) {
        socioService.reactivar(id);
    }
}