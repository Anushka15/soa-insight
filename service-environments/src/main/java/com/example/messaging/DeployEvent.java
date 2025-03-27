package com.example.messaging;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class DeployEvent implements Serializable {
    private UUID environmentId;
    private String eventType;  // CREATED, UPDATED, DELETED
    //private LocalDateTime timestamp;
    
    // Constructors, getters, setters
    
    public DeployEvent() {}
    
    public DeployEvent(UUID environmentId, String eventType) {
        this.environmentId = environmentId;
        this.eventType = eventType;
        //this.timestamp = LocalDateTime.now();
    }

    public UUID getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(UUID environmentId) {
        this.environmentId = environmentId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

//    public LocalDateTime getTimestamp() {
//        return timestamp;
//    }

//    public void setTimestamp(LocalDateTime timestamp) {
//        this.timestamp = timestamp;
//    }

}