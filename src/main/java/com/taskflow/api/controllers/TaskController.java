package com.taskflow.api.controllers;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.services.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tareas", description = "Endpoints para la gestión del ciclo de vida de tareas en TaskFlow API")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "Obtener todas las tareas", description = "Recupera una lista de tareas registradas con opción de filtrado por estado o término de búsqueda.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de tareas recuperada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetro de filtro inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Inválido\", \"message\": \"El valor 'quizas' no es válido para el parámetro 'completed'.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @Parameter(description = "Filtrar por estado: true = completadas, false = pendientes")
            @RequestParam(required = false) Boolean completed,
            @Parameter(description = "Texto a buscar dentro del título (no distingue mayúsculas)")
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(taskService.getAllTasks(completed, search));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tarea por ID", description = "Busca una tarea específica a partir de su identificador numérico único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea encontrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "ID inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Inválido\", \"message\": \"El valor 'abc' no es válido para el parámetro 'id'.\", \"path\": \"/api/v1/tasks/abc\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La tarea con ID 99 no existe\", \"path\": \"/api/v1/tasks/99\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    @Operation(summary = "Crear nueva tarea", description = "Registra una nueva tarea en el sistema y retorna el recurso creado con la cabecera Location.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tarea creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Error de Validación\", \"message\": \"Uno o más campos enviados en la solicitud contienen valores inválidos.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\", \"validationErrors\": {\"title\": \"El título de la tarea no puede estar vacío\"}}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTask.id())
                .toUri();
        return ResponseEntity.created(location).body(createdTask);
    }

    @Operation(summary = "Actualizar una tarea", description = "Reemplaza el título y la descripción de la tarea.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Error de Validación\", \"message\": \"Uno o más campos enviados en la solicitud contienen valores inválidos.\", \"path\": \"/api/v1/tasks/99\", \"timestamp\": \"2026-12-02T19:00:00\", \"validationErrors\": {\"title\": \"El título de la tarea no puede estar vacío\"}}"))),
            @ApiResponse(responseCode = "404", description = "La tarea no existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La tarea con ID 99 no existe\", \"path\": \"/api/v1/tasks/99\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO requestDTO) {
        return ResponseEntity.ok(taskService.updateTask(id, requestDTO));
    }

    @Operation(summary = "Marcar una tarea como completada")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea marcada como completada"),
            @ApiResponse(responseCode = "400", description = "ID inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Inválido\", \"message\": \"El valor 'abc' no es válido para el parámetro 'id'.\", \"path\": \"/api/v1/tasks/abc\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "404", description = "La tarea no existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La tarea con ID 99 no existe\", \"path\": \"/api/v1/tasks/99/complete\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.markAsCompleted(id));
    }

    // PATCH /api/v1/tasks/{id}/status?completed=false -> cambia el estado (true = completada, false = pendiente)
    @Operation(summary = "Cambiar el estado de una tarea",
            description = "Permite marcarla como completada (true) o devolverla a pendiente (false).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "ID inválido o falta el parámetro completed",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Requerido\", \"message\": \"Falta el parámetro obligatorio 'completed'.\", \"path\": \"/api/v1/tasks/1/status\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "404", description = "La tarea no existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La tarea con ID 99 no existe\", \"path\": \"/api/v1/tasks/99/status\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponseDTO> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado: true = completada, false = pendiente")
            @RequestParam boolean completed) {
        return ResponseEntity.ok(taskService.updateStatus(id, completed));
    }

    @Operation(summary = "Eliminar una tarea")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tarea eliminada"),
            @ApiResponse(responseCode = "400", description = "ID inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Parámetro Inválido\", \"message\": \"El valor 'abc' no es válido para el parámetro 'id'.\", \"path\": \"/api/v1/tasks/abc\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "404", description = "La tarea no existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 404, \"error\": \"Recurso No Encontrado\", \"message\": \"La tarea con ID 99 no existe\", \"path\": \"/api/v1/tasks/99\", \"timestamp\": \"2026-12-02T19:00:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/tasks\", \"timestamp\": \"2026-12-02T19:00:00\"}")))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
