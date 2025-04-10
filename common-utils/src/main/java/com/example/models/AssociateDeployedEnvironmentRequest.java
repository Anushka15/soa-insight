package com.example.models;

import java.util.UUID;

public class AssociateDeployedEnvironmentRequest {
    private String token;
    private UUID moduleId;

    public AssociateDeployedEnvironmentRequest(String token, UUID moduleId) {
        this.token = token;
        this.moduleId = moduleId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UUID getModuleId() {
        return moduleId;
    }

    public void setModuleId(UUID moduleId) {
        this.moduleId = moduleId;
    }

}
