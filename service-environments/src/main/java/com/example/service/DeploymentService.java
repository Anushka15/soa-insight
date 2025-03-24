package com.example.service;

import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.api.model.apps.Deployment;
import io.fabric8.kubernetes.api.model.apps.DeploymentBuilder;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class DeploymentService {
    private final KubernetesClient k8sClient;
    private final Map<String, DeploymentInfo> activeDeployments = new HashMap<>();
    private static final int BASE_PORT = 30000; // Min NodePort range
    private int currentPort = BASE_PORT;

    public DeploymentService(KubernetesClient k8sClient) {
        this.k8sClient = k8sClient;
    }

    public String deployImage(String imageName) {
        String deploymentName = "deployment-" + UUID.randomUUID().toString().substring(0, 8);
        int assignedPort = currentPort++;

        Deployment deployment = new DeploymentBuilder()
                .withNewMetadata()
                .withName(deploymentName)
                .endMetadata()
                .withNewSpec()
                .withReplicas(1)
                .withNewSelector()
                .addToMatchLabels("app", deploymentName)
                .endSelector()
                .withNewTemplate()
                .withNewMetadata()
                .addToLabels("app", deploymentName)
                .endMetadata()
                .withNewSpec()
                .addNewContainer()
                .withName(deploymentName)
                .withImage(imageName)
                .addNewPort()
                .withContainerPort(5000) // Flask default
                .endPort()
                .endContainer()
                .endSpec()
                .endTemplate()
                .endSpec()
                .build();

        io.fabric8.kubernetes.api.model.Service service = new ServiceBuilder()
                .withNewMetadata()
                .withName(deploymentName)
                .endMetadata()
                .withNewSpec()
                .addToSelector("app", deploymentName)
                .withType("NodePort")
                .addNewPort()
                .withProtocol("TCP")
                .withPort(5000)
                .withTargetPort(new IntOrString(5000))
                .withNodePort(assignedPort)
                .endPort()
                .endSpec()
                .build();

        k8sClient.apps().deployments().inNamespace("default").create(deployment);
        k8sClient.services().inNamespace("default").create(service);

        activeDeployments.put(deploymentName, new DeploymentInfo(deploymentName, assignedPort, System.currentTimeMillis()));

        return "Deployed " + deploymentName + " on port " + assignedPort;
    }

    public String deleteDeployment(String deploymentName) {
        k8sClient.apps().deployments().inNamespace("default").withName(deploymentName).delete();
        k8sClient.services().inNamespace("default").withName(deploymentName).delete();
        activeDeployments.remove(deploymentName);
        return "Deleted deployment " + deploymentName;
    }

    @Scheduled(fixedRate = 60000) // Runs every minute
    public void cleanupExpiredDeployments() {
        long now = System.currentTimeMillis();
        activeDeployments.values().removeIf(info -> {
            if (now - info.creationTime > 300_000) { // 5-minute timeout
                deleteDeployment(info.deploymentName);
                return true;
            }
            return false;
        });
    }

    private static class DeploymentInfo {
        String deploymentName;
        int port;
        long creationTime;

        DeploymentInfo(String deploymentName, int port, long creationTime) {
            this.deploymentName = deploymentName;
            this.port = port;
            this.creationTime = creationTime;
        }
    }
}
