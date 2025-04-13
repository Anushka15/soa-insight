package org.nl.utwente.soa.insight.service;

import org.nl.utwente.soa.insight.models.BasicDeployedEnvironment;
import org.nl.utwente.soa.insight.models.Environment;
import io.kubernetes.client.custom.IntOrString;
import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.Configuration;
import io.kubernetes.client.openapi.apis.AppsV1Api;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.*;
import io.kubernetes.client.util.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class DeploymentService {

    private static final Logger logger = LoggerFactory.getLogger(DeploymentService.class);

    public BasicDeployedEnvironment deploy(Environment environment, Long correlationId) {
        logger.info("Starting deployment for environment: {} with correlationId: {}", environment.getId(), correlationId);

        String resultIp = null;
        int resultPort = 0;

        try {
            // Load Kubernetes config
            ApiClient client = Config.defaultClient();
            Configuration.setDefaultApiClient(client);

            AppsV1Api appsApi = new AppsV1Api();
            CoreV1Api coreApi = new CoreV1Api();

            String namespace = "soa-insight";
            String deploymentName = "env-" + environment.getId().toString().substring(0, 8) + "-" + correlationId;
            String serviceName = deploymentName;

            // Create labels
            Map<String, String> labels = new HashMap<>();
            labels.put("app", deploymentName);

            // Create container
            V1Container container = new V1Container()
                    .name(deploymentName)
                    .image(environment.getImage())
                    .ports(Collections.singletonList(
                            new V1ContainerPort().containerPort(environment.getPort())
                    ));

            // Create deployment spec
            V1DeploymentSpec deploymentSpec = new V1DeploymentSpec()
                    .replicas(1)
                    .selector(new V1LabelSelector().matchLabels(labels))
                    .template(new V1PodTemplateSpec()
                            .metadata(new V1ObjectMeta().labels(labels))
                            .spec(new V1PodSpec().containers(Collections.singletonList(container))));

            // Create deployment
            V1Deployment deployment = new V1Deployment()
                    .apiVersion("apps/v1")
                    .kind("Deployment")
                    .metadata(new V1ObjectMeta().name(deploymentName).namespace(namespace))
                    .spec(deploymentSpec);

            // Create the deployment
            appsApi.createNamespacedDeployment(namespace, deployment, null, null, null, null);
            logger.info("Deployment created: {}", deploymentName);

            // Create service spec - NodePort type to make it accessible externally
            V1ServiceSpec serviceSpec = new V1ServiceSpec()
                    .selector(labels)
                    .type("NodePort")
                    .ports(Collections.singletonList(
                            new V1ServicePort()
                                    .port(environment.getPort()) // TODO change logic to assign new unique port each time
                                    .targetPort(new IntOrString(environment.getPort()))
                    ));

            // Create service
            V1Service service = new V1Service()
                    .apiVersion("v1")
                    .kind("Service")
                    .metadata(new V1ObjectMeta().name(serviceName).namespace(namespace))
                    .spec(serviceSpec);

            // Create the service
            V1Service createdService = coreApi.createNamespacedService(namespace, service, null, null, null, null);
            logger.info("Service created: {}", serviceName);

            // Get the nodePort that was assigned
            resultPort = createdService.getSpec().getPorts().get(0).getNodePort();

            // Get a node's external IP for access
            V1NodeList nodeList = coreApi.listNode(null, null, null, null, null, null, null, null, null, null);
            if (!nodeList.getItems().isEmpty()) {
                List<V1NodeAddress> addresses = nodeList.getItems().get(0).getStatus().getAddresses();
                for (V1NodeAddress address : addresses) {
                    if ("ExternalIP".equals(address.getType())) {
                        resultIp = address.getAddress();
                        break;
                    }
                }

                // If no external IP found, try to use InternalIP as fallback
                if (resultIp == null) {
                    for (V1NodeAddress address : addresses) {
                        if ("InternalIP".equals(address.getType())) {
                            resultIp = address.getAddress();
                            break;
                        }
                    }
                }
            }

        } catch (ApiException | IOException e) {
            e.printStackTrace();
            if (e instanceof ApiException) {
                ApiException apiException = (ApiException) e;
                System.err.println("Response body: " + apiException.getResponseBody());
            }
            throw new RuntimeException("Failed to deploy environment: " + e.getMessage());
        }

        logger.info("Deployment completed for environment: {} with correlationId: {}", environment.getId(), correlationId);
        return new BasicDeployedEnvironment(resultIp, resultPort);
    }

    public void restartDeployment(Environment environment, Long correlationId) {
        logger.info("Restarting deployment for environment: {} with correlationId: {}", environment.getId(), correlationId);

        try {
            // Load Kubernetes config
            ApiClient client = Config.defaultClient();
            Configuration.setDefaultApiClient(client);
            AppsV1Api appsApi = new AppsV1Api();

            String namespace = "soa-insight";
            String deploymentName = "env-" + environment.getId().toString().substring(0, 8) + "-" + correlationId;

            // Scale down to 0
            logger.info("Scaling down deployment: {}", deploymentName);
            V1Scale scaleDown = new V1Scale()
                    .metadata(new V1ObjectMeta().name(deploymentName).namespace(namespace))
                    .spec(new V1ScaleSpec().replicas(0));
            appsApi.replaceNamespacedDeploymentScale(
                    deploymentName, namespace, scaleDown, null, null, null, null);

            // Wait briefly to ensure pods are terminated
            Thread.sleep(2000);

            // Scale back up to 1
            logger.info("Scaling up deployment: {}", deploymentName);
            V1Scale scaleUp = new V1Scale()
                    .metadata(new V1ObjectMeta().name(deploymentName).namespace(namespace))
                    .spec(new V1ScaleSpec().replicas(1));
            appsApi.replaceNamespacedDeploymentScale(
                    deploymentName, namespace, scaleUp, null, null, null, null);

        } catch (ApiException | IOException | InterruptedException e) {
            logger.error("Failed to restart deployment: {}", e.getMessage());
            if (e instanceof ApiException) {
                ApiException apiException = (ApiException) e;
                logger.error("Response body: {}", apiException.getResponseBody());
            }
            throw new RuntimeException("Failed to restart environment: " + e.getMessage());
        }
        logger.info("Restart completed for environment: {} with correlationId: {}", environment.getId(), correlationId);
    }

    public void terminateDeployment(Environment environment, Long correlationId) {
        logger.info("Terminating deployment for environment: {} with correlationId: {}", environment.getId(), correlationId);

        try {
            // Load Kubernetes config
            ApiClient client = Config.defaultClient();
            Configuration.setDefaultApiClient(client);
            AppsV1Api appsApi = new AppsV1Api();

            String namespace = "soa-insight";
            String deploymentName = "env-" + environment.getId().toString().substring(0, 8) + "-" + correlationId;

            // Delete the deployment
            logger.info("Deleting deployment: {}", deploymentName);
            appsApi.deleteNamespacedDeployment(deploymentName, namespace, null, null, null, null, null, null);

        } catch (ApiException | IOException e) {
            logger.error("Failed to terminate deployment: {}", e.getMessage());
            if (e instanceof ApiException) {
                ApiException apiException = (ApiException) e;
                logger.error("Response body: {}", apiException.getResponseBody());
            }
            throw new RuntimeException("Failed to terminate environment: " + e.getMessage());
        }
        logger.info("Termination completed for environment: {} with correlationId: {}", environment.getId(), correlationId);
    }
}