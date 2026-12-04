package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Sesión 5.1 - 3.1: respuesta del login con el token JWT firmado
@Schema(description = "Respuesta de autenticación con Token JWT")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado digitalmente", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,

        @Schema(description = "Tipo de esquema de autorización", example = "Bearer")
        String tokenType
) {
    // Constructor de conveniencia: solo recibe el token y pone "Bearer" como tipo
    public AuthResponseDTO(String token) {
        this(token, "Bearer");
    }
}
