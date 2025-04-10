package com.example.models;

import java.io.Serializable;
import java.util.UUID;

public class DeployEvent implements Serializable {
    private String eventType;  // CREATED, UPDATED, DELETED
    private UserDeployedEnvironment userDeployedEnvironment;


    //private LocalDateTime timestamp;
    
    // Constructors, getters, setters
    
    public DeployEvent() {}
    
    public DeployEvent(String eventType, UserDeployedEnvironment userDeployedEnvironment) {
        this.eventType = eventType;
        this.userDeployedEnvironment = userDeployedEnvironment;
        //this.timestamp = LocalDateTime.now();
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



    //public LocalDateTime getTimestamp() {
    //    return timestamp;
    //}

//    public void setTimestamp(LocalDateTime timestamp) {
//        this.timestamp = timestamp;
//    }

}