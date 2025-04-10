package com.example.models;

import java.io.Serializable;
import java.util.UUID;

public class DeployEvent implements Serializable {
    private UUID environmentId;
    private String eventType;  // CREATED, UPDATED, DELETED
    private UserDeployedEnvironment userDeployedEnvironment;
    private String resultQueue;


    //private LocalDateTime timestamp;
    
    // Constructors, getters, setters
    
    public DeployEvent() {}
    
    public DeployEvent(UUID environmentId, String eventType, UserDeployedEnvironment userDeployedEnvironment) {
        this.environmentId = environmentId;
        this.eventType = eventType;
        this.userDeployedEnvironment = userDeployedEnvironment;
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

    public UserDeployedEnvironment getUserDeployedEnvironment() {
        return userDeployedEnvironment;
    }

    public void setUserDeployedEnvironment(UserDeployedEnvironment userDeployedEnvironment) {
        this.userDeployedEnvironment = userDeployedEnvironment;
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