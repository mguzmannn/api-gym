package com.guzman.api_gym.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ClaseRequest(
        @NotBlank @Size(max = 60) String nombre,
        @NotBlank @Size(max = 60) String instructor,
        @NotNull @Future LocalDateTime fechaHoraInicio,
        @NotNull @Positive Integer duracionMinutos,
        @NotNull @Positive Integer cupoMaximo
) {
}