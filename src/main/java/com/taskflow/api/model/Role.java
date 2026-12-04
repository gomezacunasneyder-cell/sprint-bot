package com.taskflow.api.model;

// Sesión 5.1: roles de los usuarios. Solo ADMIN y DEV pueden usar los recursos de la API; USER es denegado (403)
public enum Role {
    ADMIN,
    DEV,
    USER
}
