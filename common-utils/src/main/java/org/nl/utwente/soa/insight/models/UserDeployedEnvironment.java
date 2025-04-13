package org.nl.utwente.soa.insight.models;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_deployed_environments")
@Getter
@Setter
@AllArgsConstructor
@Builder
public class UserDeployedEnvironment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "deployed_ip")
    private String deployedIp;

    @Column(name = "deployed_port")
    private Integer deployedPort;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "environment_id")
    private UUID environmentId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    public UserDeployedEnvironment(UUID userId, String deployedIp, Integer deployedPort, UUID environmentId) {
        this.userId = userId;
        this.deployedIp = deployedIp;
        this.deployedPort = deployedPort;
        this.environmentId = environmentId;
    }

    public UserDeployedEnvironment() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getDeployedIp() {
        return deployedIp;
    }

    public void setDeployedIp(String deployedIp) {
        this.deployedIp = deployedIp;
    }

    public Integer getDeployedPort() {
        return deployedPort;
    }

    public void setDeployedPort(Integer deployedPort) {
        this.deployedPort = deployedPort;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public void setCreatedAt() {
        this.createdAt = OffsetDateTime.now();
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }


    public UUID getEnvironmentId() {
        return environmentId;
    }

    public void setEnvironmentId(UUID environmentId) {
        this.environmentId = environmentId;
    }
}
