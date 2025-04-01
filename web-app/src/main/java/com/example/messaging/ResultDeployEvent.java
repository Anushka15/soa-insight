package com.example.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.UUID;

public class ResultDeployEvent implements Serializable {
    @JsonProperty("environmentId")
    private UUID environmentId;

    @JsonProperty("status")
    private String status;

    @JsonProperty("eventType")
    private String eventType;


    @JsonProperty("result_ip")
    private String result_ip;

    @JsonProperty("result_port")
    private int result_port;

    @JsonProperty("correlationId")
    private UUID correlationId;

    @JsonProperty("queueName")
    private String queueName;


    // Constructors, getters, setters

    public ResultDeployEvent() {}

    public ResultDeployEvent(UUID environmentId, String eventType, String result_ip, int result_port) {
        this.environmentId = environmentId;
        this.eventType = eventType;
        this.result_ip = result_ip;
        this.result_port = result_port;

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

    public String getResult_ip() {
        return result_ip;
    }

    public void setResult_ip(String result_ip) {
        this.result_ip = result_ip;
    }

    public int getResult_port() {
        return result_port;
    }

    public void setResult_port(int result_port) {
        this.result_port = result_port;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    public String getQueueName() {
        return queueName;
    }

    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }


}