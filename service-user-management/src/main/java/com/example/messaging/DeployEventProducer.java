package com.example.messaging;

import com.example.models.DeployEvent;
import com.example.models.UserDeployedEnvironment;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

@Component
public class DeployEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(DeployEventProducer.class);

    private final RestTemplate restTemplate = new RestTemplate();

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public DeployEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDeployCreatedEvent(UserDeployedEnvironment userDeployedEnvironment) {
        logger.info("Publishing deploy created event for environmentId: {} with correlationId: {}", userDeployedEnvironment.getEnvironmentId(), userDeployedEnvironment.getId());


        // Send the deployment event
        DeployEvent event = new DeployEvent( "CREATED", userDeployedEnvironment);
        rabbitTemplate.convertAndSend("soa-insight-exchange", "deploy.created", event);
    }

    public void publishDeployRestartEvent(UserDeployedEnvironment userDeployedEnvironment) {
        logger.info("Publishing deploy restart event for environmentId: {} with correlationId: {}", userDeployedEnvironment.getEnvironmentId(), userDeployedEnvironment.getId());

        // Send the deployment event
        DeployEvent event = new DeployEvent( "RESTART", userDeployedEnvironment);
        rabbitTemplate.convertAndSend("soa-insight-exchange", "deploy.restart", event);
    }

    public void publishDeployTerminateEvent(UserDeployedEnvironment userDeployedEnvironment) {
        logger.info("Publishing deploy delete event for environmentId: {} with correlationId: {}", userDeployedEnvironment.getEnvironmentId(), userDeployedEnvironment.getId());

        // Send the deployment event
        DeployEvent event = new DeployEvent( "TERMINATE", userDeployedEnvironment);
        rabbitTemplate.convertAndSend("soa-insight-exchange", "deploy.deleted", event);
    }
}