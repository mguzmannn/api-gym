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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;


@Tag(name = "Socios", description = "Alta, consulta, baja y reactivación de socios")
@RestController
@RequestMapping("/api/socios")
public class SocioController {

    private final SocioService socioService;

    public SocioController(SocioService socioService) {
        this.socioService = socioService;
    }

    @Operation(summary = "Registrar un socio")
    @ApiResponse(responseCode = "201", description = "Socio creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "El DNI o el email ya existen", content = @Content)
    @PostMapping
    public ResponseEntity<SocioResponse> crear(@Valid @RequestBody SocioRequest request) {
        SocioResponse socio = socioService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/socios/" + socio.id()))
                .body(socio);
    }

    @Operation(summary = "Dar de baja un socio")
    @ApiResponse(responseCode = "204", description = "Socio dado de baja")
    @ApiResponse(responseCode = "404", description = "Socio no encontrado", content = @Content)
    @PatchMapping("/{id}/baja")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void darDeBaja(@PathVariable UUID id) {
        socioService.darDeBaja(id);
    }

    @Operation(summary = "Buscar un socio por ID")
    @ApiResponse(responseCode = "200", description = "Socio encontrado")
    @ApiResponse(responseCode = "404", description = "Socio no encontrado", content = @Content)
    @GetMapping("/{id}")
    public SocioResponse buscarPorId(@PathVariable UUID id){
        return socioService.buscarPorId(id);
    }

    @Operation(summary = "Listar socios activos")
    @ApiResponse(responseCode = "200", description = "Lista de socios activos")
    @GetMapping
    public List<SocioResponse> listarActivos(){
        return socioService.listarActivos();
    }

    @Operation(summary = "Reactivar un socio")
    @ApiResponse(responseCode = "204", description = "Socio reactivado")
    @ApiResponse(responseCode = "404", description = "Socio no encontrado", content = @Content)
    @PatchMapping("/{id}/reactivacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reactivar(@PathVariable UUID id) {
        socioService.reactivar(id);
    }
}