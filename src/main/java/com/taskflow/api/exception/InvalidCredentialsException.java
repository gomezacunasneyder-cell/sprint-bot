package com.taskflow.api.exception;

// Sesión 5.1: se lanza cuando el usuario no existe o la contraseña no coincide (se responde con 401)
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
