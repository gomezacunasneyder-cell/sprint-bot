package com.taskflow.api.services;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.UserRequestDTO;
import com.taskflow.api.dto.UserResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.InvalidCredentialsException;
import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.JwtProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    // Inyección de dependencias por constructor
    public AuthService(UserRepository userRepository, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    // Registro: si el usuario ya existe -> 409. Si no, lo guarda con su rol y devuelve el usuario creado.
    @Transactional
    public UserResponseDTO register(UserRequestDTO requestDTO) {
        if (userRepository.existsByUsername(requestDTO.username())) {
            throw new DuplicateResourceException("Ya existe un usuario con el nombre: " + requestDTO.username());
        }
        // Sesión 5.1: si no se envía rol, se registra como USER
        Role role = requestDTO.role() != null ? requestDTO.role() : Role.USER;
        User user = new User(requestDTO.username(), requestDTO.password(), role);
        User savedUser = userRepository.save(user);
        return UserResponseDTO.fromEntity(savedUser);
    }

    // Sesión 5.1 - 3.3: el usuario debe existir en MySQL y la contraseña debe coincidir.
    // Si es correcto se emite el token JWT; si no -> 401.
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO loginRequest) {
        User user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new InvalidCredentialsException("Usuario o contraseña incorrectos"));

        if (!user.getPassword().equals(loginRequest.password())) {
            throw new InvalidCredentialsException("Usuario o contraseña incorrectos");
        }
        // Sesión 5.1: el rol viaja dentro del token (claim "role")
        String token = jwtProvider.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponseDTO(token);
    }
}
