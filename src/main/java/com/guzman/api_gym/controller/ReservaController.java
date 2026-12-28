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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Tag(name = "Reservas", description = "Creación, consulta, confirmación y cancelación de reservas")
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {
    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService){
        this.reservaService = reservaService;
    }

    @Operation(summary = "Crear una reserva")
    @ApiResponse(responseCode = "201", description = "Reserva creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Socio o clase no encontrados", content = @Content)
    @ApiResponse(responseCode = "409", description = "Socio o clase inactivos, clase ya comenzada o reserva vigente duplicada", content = @Content)
    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request) {
        ReservaResponse reserva = reservaService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/reservas/" + reserva.id()))
                .body(reserva);
    }

    @Operation(summary = "Buscar una reserva por ID")
    @ApiResponse(responseCode = "200", description = "Reserva encontrada")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content)
    @GetMapping("/{id}")
    public ReservaResponse buscarPorId(@PathVariable UUID id) {
        return reservaService.buscarPorId(id);
    }

    @Operation(summary = "Listar reservas por socio")
    @ApiResponse(responseCode = "200", description = "Lista de reservas del socio")
    @ApiResponse(responseCode = "400", description = "Falta el parámetro socioId", content = @Content)
    @ApiResponse(responseCode = "404", description = "Socio no encontrado", content = @Content)
    @GetMapping
    public List<ReservaResponse> listarPorSocio(@RequestParam UUID socioId) {
        return reservaService.listarPorSocio(socioId);
    }

    @Operation(summary = "Confirmar una reserva")
    @ApiResponse(responseCode = "200", description = "Reserva confirmada")
    @ApiResponse(responseCode = "404", description = "Reserva o clase no encontradas", content = @Content)
    @ApiResponse(responseCode = "409", description = "Clase inactiva, ya comenzada, sin cupo o transición de estado inválida", content = @Content)
    @PatchMapping("/{id}/confirmacion")
    public ReservaResponse confirmar(@PathVariable UUID id){
        return reservaService.confirmar(id);
    }
    
    @Operation(summary = "Cancelar una reserva y aplicar la penalización que corresponda")
    @ApiResponse(responseCode = "200", description = "Reserva cancelada")
    @ApiResponse(responseCode = "404", description = "Reserva no encontrada", content = @Content)
    @ApiResponse(responseCode = "409", description = "La reserva ya se encuentra cancelada", content = @Content)
    @PatchMapping("/{id}/cancelacion")
    public ReservaResponse cancelar(@PathVariable UUID id){
        return reservaService.cancelar(id);
    }
    
}