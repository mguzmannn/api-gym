package com.guzman.api_gym.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ReservaRequest(
    @NotNull UUID socioId,
    @NotNull UUID claseId
){

}