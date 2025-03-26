package com.example.messaging;

import java.io.Serializable;
import java.time.LocalDateTime;

public class DeployEvent implements Serializable {
    private int environmentId;
    private String eventType;  // CREATED, UPDATED, DELETED
    //private LocalDateTime timestamp;
    
    // Constructors, getters, setters
    
    public DeployEvent() {}
    
    public DeployEvent(int environmentId, String eventType) {
        this.environmentId = environmentId;
        this.eventType = eventType;
        //this.timestamp = LocalDateTime.now();
    }

    public int getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(int environmentId) {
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