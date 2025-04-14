package org.nl.utwente.soa.insight.messaging;

import org.nl.utwente.soa.insight.models.BasicDeployedEnvironment;
import org.nl.utwente.soa.insight.models.DeployEvent;
import org.nl.utwente.soa.insight.models.Environment;
import org.nl.utwente.soa.insight.models.UserDeployedEnvironment;
import org.nl.utwente.soa.insight.repository.EnvironmentsRepository;
import org.nl.utwente.soa.insight.service.DeploymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

@Component
public class DeployEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(DeployEventConsumer.class);

    private final RestTemplate restTemplate = new RestTemplate();

    private final DeploymentService deploymentService;
    private final EnvironmentsRepository environmentsRepository;

    @Autowired
    public DeployEventConsumer(DeploymentService deploymentService, EnvironmentsRepository environmentsRepository) {
        this.deploymentService = deploymentService;
        this.environmentsRepository = environmentsRepository;
    }

    @RabbitListener(queues = "deploy-events", ackMode = "MANUAL")
    public void receiveDeployEvent(DeployEvent event, Channel channel,
                                   @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        logger.info("Received deploy event: {} (ID: {})", event.getEventType(), event.getUserDeployedEnvironment().getEnvironmentId());

        try {
            switch (event.getEventType()) {
                case "CREATED":
                    Environment environment = environmentsRepository.findById(event.getUserDeployedEnvironment().getEnvironmentId()).orElse(null);
                    if (environment != null) {
                        logger.info("Creating instance for environmentId: {} with correlationId: {}",
                        event.getUserDeployedEnvironment().getEnvironmentId(), event.getUserDeployedEnvironment());
                        BasicDeployedEnvironment basicDeployedEnvironment = deploymentService.deploy(environment, event.getUserDeployedEnvironment().getId());
                        UserDeployedEnvironment userDeployedEnvironment = event.getUserDeployedEnvironment();
                        userDeployedEnvironment.setDeployedPort(basicDeployedEnvironment.getResultPort());
                        userDeployedEnvironment.setDeployedIp(basicDeployedEnvironment.getResultIp());
                        userDeployedEnvironment.setDisplayName(environment.getName());

                        restTemplate.put("http://nginx/api/service-users/associate-instance", userDeployedEnvironment);
                    } else {
                        logger.warn("Environment not found for ID: {}", event.getUserDeployedEnvironment().getEnvironmentId());
                    }
                    break;
                case "RESTART":
                    // TODO contact put endpoint to update name
                    Environment restartEnvironment = environmentsRepository.findById(event.getUserDeployedEnvironment().getEnvironmentId()).orElse(null);
                    deploymentService.restartDeployment(restartEnvironment, event.getUserDeployedEnvironment().getId());
                    break;
                case "TERMINATE":
                    Environment terminateEnvironment = environmentsRepository.findById(event.getUserDeployedEnvironment().getEnvironmentId()).orElse(null);
                    try {
                        deploymentService.terminateDeployment(terminateEnvironment, event.getUserDeployedEnvironment().getId());
                        restTemplate.delete("http://nginx/api/service-users/delete-instance/" + event.getUserDeployedEnvironment().getId());
                    } catch (Exception e) {
                        logger.error("Error terminating deployment for environmentId: {} with correlationId: {}",
                                event.getUserDeployedEnvironment().getEnvironmentId(), event.getUserDeployedEnvironment(), e);
                    }
                    break;
                default:
                    logger.warn("Unknown event type: {}", event.getEventType());
            }
            // Acknowledge the message was processed successfully
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            logger.error("Error while processing event for environmentId: {} with correlationId: {}",
                    event.getUserDeployedEnvironment().getEnvironmentId(), event.getUserDeployedEnvironment(), e);
            try {
                // Acknowledge the message even though there was an error
                // false = don't requeue
                channel.basicReject(deliveryTag, false);
                // Alternative: channel.basicAck(deliveryTag, false);
            } catch (IOException ioException) {
                logger.error("Error acknowledging message", ioException);
            }
        }
    }
}