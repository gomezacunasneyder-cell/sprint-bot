package com.taskflow.api.controllers;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.UserRequestDTO;
import com.taskflow.api.dto.UserResponseDTO;
import com.taskflow.api.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Sesión 5.1 - 3.3: registro de usuarios e inicio de sesión con emisión de tokens JWT
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Endpoints para registro, inicio de sesión y emisión de tokens JWT")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar un usuario", description = "Crea un usuario nuevo y devuelve el usuario creado (sin la contraseña).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario registrado"),
            @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Error de Validación\", \"message\": \"Uno o más campos enviados en la solicitud contienen valores inválidos.\", \"path\": \"/api/v1/auth/register\", \"timestamp\": \"2026-12-03T18:30:00\", \"validationErrors\": {\"password\": \"La contraseña no puede estar vacía\"}}"))),
            @ApiResponse(responseCode = "409", description = "El nombre de usuario ya existe",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 409, \"error\": \"Conflicto de Recurso\", \"message\": \"Ya existe un usuario con el nombre: steven\", \"path\": \"/api/v1/auth/register\", \"timestamp\": \"2026-12-03T18:30:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/auth/register\", \"timestamp\": \"2026-12-03T18:30:00\"}")))
    })
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO requestDTO) {
        UserResponseDTO createdUser = authService.register(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica al usuario con credenciales y emite un Token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso: devuelve el token JWT"),
            @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 400, \"error\": \"Error de Validación\", \"message\": \"Uno o más campos enviados en la solicitud contienen valores inválidos.\", \"path\": \"/api/v1/auth/login\", \"timestamp\": \"2026-12-03T18:30:00\", \"validationErrors\": {\"username\": \"El nombre de usuario es obligatorio\"}}"))),
            @ApiResponse(responseCode = "401", description = "Usuario no registrado o contraseña incorrecta",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 401, \"error\": \"No Autorizado\", \"message\": \"Usuario o contraseña incorrectos\", \"path\": \"/api/v1/auth/login\", \"timestamp\": \"2026-12-03T18:30:00\"}"))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDTO.class), examples = @ExampleObject(value = "{\"status\": 500, \"error\": \"Error Interno del Servidor\", \"message\": \"Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.\", \"path\": \"/api/v1/auth/login\", \"timestamp\": \"2026-12-03T18:30:00\"}")))
    })
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }
}
