package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

// Sesión 5.1 - 3.1: credenciales que envía el cliente para iniciar sesión
@Schema(description = "Credenciales para inicio de sesión")
public record LoginRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Schema(example = "admin")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Schema(example = "admin123")
        String password
) {}
