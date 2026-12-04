package com.taskflow.api.dto;

import com.taskflow.api.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

// Sesión 5.1: lo que la API devuelve del usuario. La contraseña NUNCA se devuelve.
@Schema(description = "Información pública del usuario")
public record UserResponseDTO(
        @Schema(description = "Identificador único del usuario", example = "1")
        Long id,

        @Schema(description = "Nombre de usuario", example = "steven")
        String username,

        @Schema(description = "Rol del usuario", example = "DEV")
        String role
) {
    public static UserResponseDTO fromEntity(User user) {
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getRole().name());
    }
}
