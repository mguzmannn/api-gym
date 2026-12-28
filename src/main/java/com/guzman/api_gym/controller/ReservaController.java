package com.guzman.api_gym.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.guzman.api_gym.dto.ReservaRequest;
import com.guzman.api_gym.dto.ReservaResponse;
import com.guzman.api_gym.service.ReservaService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/reservas")
public class ReservaController {
    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService){
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request) {
        ReservaResponse reserva = reservaService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/reservas/" + reserva.id()))
                .body(reserva);
    }

    @GetMapping("/{id}")
    public ReservaResponse buscarPorId(@PathVariable UUID id) {
        return reservaService.buscarPorId(id);
    }

    @GetMapping
    public List<ReservaResponse> listarPorSocio(@RequestParam UUID socioId) {
        return reservaService.listarPorSocio(socioId);
    }

    @PatchMapping("/{id}/confirmacion")
    public ReservaResponse confirmar(@PathVariable UUID id){
        return reservaService.confirmar(id);
    }
    
    @PatchMapping("/{id}/cancelacion")
    public ReservaResponse cancelar(@PathVariable UUID id){
        return reservaService.cancelar(id);
    }
    
}