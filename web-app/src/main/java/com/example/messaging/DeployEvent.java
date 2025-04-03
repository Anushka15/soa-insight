package com.example.messaging;

import java.io.Serializable;
import java.util.UUID;

public class DeployEvent implements Serializable {
    private UUID environmentId;
    private String eventType;  // CREATED, UPDATED, DELETED
    private UUID correlationId;
    private String resultQueue;


    //private LocalDateTime timestamp;
    
    // Constructors, getters, setters
    
    public DeployEvent() {}
    
    public DeployEvent(UUID environmentId, String eventType, UUID correlationId) {
        this.environmentId = environmentId;
        this.eventType = eventType;
        this.correlationId = correlationId;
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

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    public String getResultQueue() {
        return resultQueue;
    }

    public void setResultQueue(String resultQueue) {
        this.resultQueue = resultQueue;
    }


    //public LocalDateTime getTimestamp() {
    //    return timestamp;
    //}

//    public void setTimestamp(LocalDateTime timestamp) {
//        this.timestamp = timestamp;
//    }

}