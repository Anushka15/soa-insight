package com.example.models;

import jakarta.persistence.*;

@Entity
@Table(name = "modules")
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "environment_id")
    private int environment_id;

    // Constructors, getters, and setters

    public Module(int id, String name, String description, int environment_id) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.environment_id = environment_id;
    }

    public Module() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getEnvironmentId() {
        return environment_id;
    }

    public void setEnvironmentId(int environment_id) {
        this.environment_id = environment_id;
    }
}