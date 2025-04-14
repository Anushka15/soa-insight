package org.nl.utwente.soa.insight.models;


import java.util.UUID;

public class ModuleRequest {
    private String title;
    private String text;
    private UUID environmentId;
    private Integer number;

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public UUID getEnvironmentId() { return environmentId; }
    public void setEnvironmentId(UUID environmentId) { this.environmentId = environmentId; }
    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }
}