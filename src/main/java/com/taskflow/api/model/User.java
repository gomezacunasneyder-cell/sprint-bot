package com.taskflow.api.model;

import jakarta.persistence.*;

// Sesión 5.1: entidad de usuarios para el registro y el login (tabla "users")
@Entity
@Table(name = "users")
public class User {

    // Llave primaria autoincremental
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // unique = true -> no puede haber dos usuarios con el mismo nombre
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Por ahora se guarda tal cual. Cuando se agregue Spring Security se guardará cifrada con BCrypt
    @Column(nullable = false, length = 100)
    private String password;

    // Sesión 5.1: rol del usuario (ADMIN, DEV o USER). Se guarda como texto en la columna "role"
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Role role;

    // Constructor sin argumentos obligatorio para JPA
    public User() {}

    // Si no se indica rol, el usuario es USER
    public User(String username, String password) {
        this(username, password, Role.USER);
    }

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public Long getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
