package com.taskflow.api.model;

import jakarta.persistence.*;

// @Entity: esta clase se mapea a una tabla de la base de datos
@Entity
// @Table: nombre de la tabla en la base de datos ("categories")
@Table(name = "categories")
public class Category {

    // @Id: llave primaria de la tabla
    @Id
    // @GeneratedValue(IDENTITY): el id lo genera la base de datos (autoincremental)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // nullable = false -> obligatoria (NOT NULL); unique = true -> no se repite el nombre; length = 50 -> máximo 50 caracteres
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    // @Column(length = 255): descripción opcional de hasta 255 caracteres
    @Column(length = 255)
    private String description;

    // Constructor sin argumentos obligatorio para JPA
    public Category() {}

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // Getters y Setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
