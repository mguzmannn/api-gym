package com.guzman.api_gym.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.guzman.api_gym.dto.ClaseRequest;
import com.guzman.api_gym.dto.ClaseResponse;
import com.guzman.api_gym.service.ClaseService;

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




@RestController
@RequestMapping("/api/clases")
public class ClaseController {
    private final ClaseService claseService;
    private final Clock clock;
    

    public ClaseController(ClaseService claseService, Clock clock){
        this.claseService = claseService;
        this.clock = clock;
    }

    @PostMapping
    public ResponseEntity<ClaseResponse> crear(@Valid @RequestBody ClaseRequest request) {
        ClaseResponse clase = claseService.crear(request);
        return ResponseEntity
                .created(URI.create("/api/clases/" + clase.id()))
                .body(clase);
    }
    
    @GetMapping("/{id}")
    public ClaseResponse buscarPorId(@PathVariable UUID id) {
        return claseService.buscarPorId(id);
    }
    
    @GetMapping
    public List<ClaseResponse> listarProximas(){
        return claseService.listarProximas(LocalDateTime.now(clock));
    }

    @PatchMapping("/{id}/desactivacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable UUID id){
        claseService.desactivar(id);
    }

    @PatchMapping("/{id}/activacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
     public void activar(@PathVariable UUID id){
        claseService.activar(id);
    }
}
