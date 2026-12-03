package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Respuesta estándar de error de TaskFlow API")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(
        @Schema(description = "Código de estado HTTP", example = "400")
        int status,

        @Schema(description = "Tipo de error", example = "Error de Validación")
        String error,

        @Schema(description = "Mensaje legible para el cliente", example = "Uno o más campos enviados en la solicitud contienen valores inválidos.")
        String message,

        @Schema(description = "Ruta de la petición que falló", example = "/api/v1/tasks")
        String path,

        @Schema(description = "Fecha y hora del error", example = "2026-12-02T19:00:00")
        LocalDateTime timestamp,

        @Schema(description = "Errores por campo (solo en errores de validación 400)", example = "{\"title\": \"El título de la tarea no puede estar vacío\"}")
        Map<String, String> validationErrors
) {
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}
