package org.nl.utwente.soa.insight.models;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.deser.std.UUIDDeserializer;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.util.UUID;

public class AssociateDeployedEnvironmentRequest {
    private String token;

    @JsonSerialize(using = ToStringSerializer.class)
    @JsonDeserialize(using = UUIDDeserializer.class)
    private UUID moduleId;

    public AssociateDeployedEnvironmentRequest() {
    }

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
