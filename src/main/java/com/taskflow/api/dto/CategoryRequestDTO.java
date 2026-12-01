package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Objeto de transferencia de datos para la creación de una categoría")
public record CategoryRequestDTO(
        // Reto 4.1 - Consigna 1: el nombre es obligatorio
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Schema(description = "Nombre único de la categoría", example = "Trabajo")
        String name,

        // Reto 4.1 - Consigna 1: máximo 255 caracteres (igual que la columna description de Category)
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Descripción de la categoría", example = "Proyectos laborales")
        String description
) {}
