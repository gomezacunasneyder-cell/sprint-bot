package com.taskflow.api.controllers;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.services.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categorías", description = "Endpoints para la gestión de categorías de tareas")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // GET /api/v1/categories -> 200 OK con la lista de DTOs
    @Operation(summary = "Listar categorías")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de categorías"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/categories\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // POST /api/v1/categories -> 201 Created con la cabecera Location
    // Si el nombre ya existe, CategoryService lanza DuplicateResourceException y el GlobalExceptionHandler responde 409
    @Operation(summary = "Crear una categoría",
            description = "Crea una categoría. El nombre no se puede repetir (no distingue mayúsculas).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoría creada"),
            @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Error de Validación\", \"message\": \"Uno o más campos enviados en la solicitud contienen valores inválidos.\", \"path\": \"/api/v1/categories\", \"timestamp\": \"2026-12-02T19:00:00\", \"validationErrors\": {\"name\": \"El nombre de la categoría no puede estar vacío\"}}"))),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 409, \"error\": \"Conflicto de Recurso\", \"message\": \"Ya existe una categoría con el nombre: Trabajo\", \"path\": \"/api/v1/categories\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/categories\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        CategoryResponseDTO createdCategory = categoryService.createCategory(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdCategory.id())
                .toUri();
        return ResponseEntity.created(location).body(createdCategory);
    }

    // DELETE /api/v1/categories/{id} -> 204 No Content si elimina o 404 Not Found si no existe
    @Operation(summary = "Eliminar una categoría")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "400", description = "ID inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Inválido\", \"message\": \"El valor 'abc' no es válido para el parámetro 'id'.\", \"path\": \"/api/v1/categories/abc\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "404", description = "La categoría no existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La categoría con ID 99 no existe\", \"path\": \"/api/v1/categories/99\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/categories\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
