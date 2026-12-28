package com.guzman.api_gym.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.guzman.api_gym.dto.ClaseRequest;
import com.guzman.api_gym.dto.ClaseResponse;
import com.guzman.api_gym.service.ClaseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.net.URI;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;


@Tag(name = "Clases", description = "Alta, consulta, desactivación y activación de clases")
@RestController
@RequestMapping("/api/clases")
public class ClaseController {
    private final ClaseService claseService;
    private final Clock clock;
    

    public ClaseController(ClaseService claseService, Clock clock){
        this.claseService = claseService;
        this.clock = clock;
    }

    @Operation(summary = "Crear una clase")
    @ApiResponse(responseCode = "201", description = "Clase creada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "Ya existe una clase en ese horario con ese nombre o instructor", content = @Content)
    @PostMapping
    public ResponseEntity<ClaseResponse> crear(@Valid @RequestBody ClaseRequest request) {
        ClaseResponse clase = claseService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/clases/" + clase.id()))
                .body(clase);
    }
    
    @Operation(summary = "Buscar una clase por ID")
    @ApiResponse(responseCode = "200", description = "Clase encontrada")
    @ApiResponse(responseCode = "404", description = "Clase no encontrada", content = @Content)
    @GetMapping("/{id}")
    public ClaseResponse buscarPorId(@PathVariable UUID id) {
        return claseService.buscarPorId(id);
    }
    
    @Operation(summary = "Listar próximas clases")
    @ApiResponse(responseCode = "200", description = "Lista de próximas clases")
    @GetMapping
    public List<ClaseResponse> listarProximas(){
        return claseService.listarProximas(LocalDateTime.now(clock));
    }

    @Operation(summary = "Desactivar una clase")
    @ApiResponse(responseCode = "204", description = "Clase desactivada")
    @ApiResponse(responseCode = "404", description = "Clase no encontrada", content = @Content)
    @PatchMapping("/{id}/desactivacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable UUID id){
        claseService.desactivar(id);
    }

    @Operation(summary = "Activar una clase")
    @ApiResponse(responseCode = "204", description = "Clase activada")
    @ApiResponse(responseCode = "404", description = "Clase no encontrada", content = @Content)
    @PatchMapping("/{id}/activacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
     public void activar(@PathVariable UUID id){
        claseService.activar(id);
    }
}
