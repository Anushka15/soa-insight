package com.example.messaging;

import com.example.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DeployEventProducer {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public DeployEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDeployCreatedEvent(UUID environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "CREATED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.created", event);
    }

    public void publishDeployUpdatedEvent(UUID environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "UPDATED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.updated", event);
    }

    public void publishDeployDeletedEvent(UUID environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "DELETED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.deleted", event);
    }
}