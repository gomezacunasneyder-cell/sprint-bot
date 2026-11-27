package com.taskflow.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// @Entity: le dice a JPA/Hibernate que esta clase se mapea a una tabla de la base de datos
@Entity
// @Table: define el nombre de la tabla en la base de datos ("tasks")
@Table(name = "tasks")
public class Task {

    // @Id: marca este atributo como la llave primaria (PRIMARY KEY) de la tabla
    @Id
    // @GeneratedValue(IDENTITY): la base de datos genera el id automáticamente (autoincremental)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: configura la columna. nullable = false -> obligatoria (NOT NULL); length = 100 -> máximo 100 caracteres
    @Column(nullable = false, length = 100)
    private String title;

    // @Column(length = 500): columna opcional de hasta 500 caracteres
    @Column(length = 500)
    private String description;

    // @Column(nullable = false): el estado "completed" no puede ser nulo
    @Column(nullable = false)
    private boolean completed;

    // name = "created_at": nombre de la columna en SQL (snake_case)
    // updatable = false: una vez insertada, la fecha de creación no se puede modificar
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructor sin argumentos obligatorio para el contexto de persistencia JPA
    public Task() {}

    public Task(String title, String description) {
        this.title = title;
        this.description = description;
        this.completed = false;
    }

    // @PrePersist: callback automático de JPA ejecutado justo antes del primer INSERT
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // Getters y Setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
