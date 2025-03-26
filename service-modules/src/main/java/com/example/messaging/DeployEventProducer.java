package com.example.messaging;

import com.example.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
public class DeployEventProducer {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public DeployEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDeployCreatedEvent(int environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "CREATED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.created", event);
    }

    public void publishDeployUpdatedEvent(int environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "UPDATED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.updated", event);
    }

    public void publishDeployDeletedEvent(int environmentId) {
        DeployEvent event = new DeployEvent(environmentId, "DELETED");
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "deploy.deleted", event);
    }
}