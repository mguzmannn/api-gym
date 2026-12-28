package com.guzman.api_gym.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("API de Gestión de Turnos de Gimnasio")
                .description("Gestiona socios, clases y reservas, con control de cupo y penalizaciones por cancelación.")
                .version("1.0"));
    }
}