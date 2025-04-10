package com.example.messaging;

import com.example.models.BasicDeployedEnvironment;
import com.example.models.DeployEvent;
import com.example.models.Environment;
import com.example.models.UserDeployedEnvironment;
import com.example.repository.EnvironmentsRepository;
import com.example.service.DeploymentService;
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
        logger.info("Received deploy event: {} (ID: {})", event.getEventType(), event.getEnvironmentId());

        try {
            switch (event.getEventType()) {
                case "CREATED":
                    Environment environment = environmentsRepository.findById(event.getEnvironmentId()).orElse(null);
                    if (environment != null) {
                        logger.info("Creating instance for environmentId: {} with correlationId: {}",
                        event.getEnvironmentId(), event.getUserDeployedEnvironment());
                        BasicDeployedEnvironment basicDeployedEnvironment = deploymentService.deploy(environment, event.getUserDeployedEnvironment().getId());
                        UserDeployedEnvironment userDeployedEnvironment = event.getUserDeployedEnvironment();
                        userDeployedEnvironment.setDeployedPort(basicDeployedEnvironment.getResultPort());
                        userDeployedEnvironment.setDeployedIp(basicDeployedEnvironment.getResultIp());

                        restTemplate.put("http://nginx/api/users/associate-deployed-environment", userDeployedEnvironment);
                    } else {
                        logger.warn("Environment not found for ID: {}", event.getEnvironmentId());
                    }
                    break;
                case "UPDATED":
                    // notificationService.notifyUsersAboutCourseUpdate(event);
                    break;
                case "DELETED":
                    // notificationService.notifyUsersAboutCourseRemoval(event);
                    break;
                default:
                    logger.warn("Unknown event type: {}", event.getEventType());
            }
            // Acknowledge the message was processed successfully
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            logger.error("Error while processing event for environmentId: {} with correlationId: {}",
                    event.getEnvironmentId(), event.getUserDeployedEnvironment(), e);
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