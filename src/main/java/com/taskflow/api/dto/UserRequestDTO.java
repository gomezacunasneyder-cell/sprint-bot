package com.taskflow.api.dto;

import com.taskflow.api.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Sesión 5.1: lo que envía el cliente para registrarse o iniciar sesión
@Schema(description = "Credenciales del usuario para el registro y el inicio de sesión")
public record UserRequestDTO(
        @NotBlank(message = "El nombre de usuario no puede estar vacío")
        @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
        @Schema(description = "Nombre de usuario único", example = "steven")
        String username,

        @NotBlank(message = "La contraseña no puede estar vacía")
        @Size(min = 4, max = 100, message = "La contraseña debe tener entre 4 y 100 caracteres")
        @Schema(description = "Contraseña del usuario", example = "12345")
        String password,

        // Sesión 5.1: rol opcional (ADMIN, DEV o USER). Si no se envía, se registra como USER
        @Schema(description = "Rol del usuario: ADMIN, DEV o USER (por defecto USER)", example = "DEV")
        Role role
) {}
