package com.taskflow.api.exception;

// Reto 4.1 - Consigna 2: excepción de dominio para recursos que ya existen (se responde con 409 Conflict)
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
