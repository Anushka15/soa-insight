package org.nl.utwente.soa.insight.models;

import java.util.UUID;

public class DeploymentStatus {
    private UUID environmentId;
    private String status;
    private String ipAddress;
    private int port;
    private UUID correlationId;

    // Add constructors, getters, and setters

    public DeploymentStatus() {
    }

    public DeploymentStatus(UUID environmentId, String status, String ipAddress, int port, UUID correlationId) {
        this.environmentId = environmentId;
        this.status = status;
        this.ipAddress = ipAddress;
        this.port = port;
        this.correlationId = correlationId;
    }

    public UUID getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(UUID environmentId) {
        this.environmentId = environmentId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    @Override
    public String toString() {
        return "DeploymentStatus{" +
                "environmentId=" + environmentId +
                ", status='" + status + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", port=" + port +
                ", correlationId=" + correlationId +
                '}';
    }
}