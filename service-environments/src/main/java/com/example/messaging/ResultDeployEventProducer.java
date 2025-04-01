package com.example.messaging;

import com.example.config.RabbitMQConfig;
import com.example.models.BasicDeployedEnvironment;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ResultDeployEventProducer {

    private final RabbitTemplate rabbitTemplate;

    @Autowired
    public ResultDeployEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishDeployCreatedEvent(UUID environmentId, BasicDeployedEnvironment basicDeployedEnvironment, UUID correlationId, String queueName) {
        ResultDeployEvent event = new ResultDeployEvent(environmentId, "CREATED", basicDeployedEnvironment.getResultIp(), basicDeployedEnvironment.getResultPort());
        event.setCorrelationId(correlationId);
        event.setQueueName(queueName);
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "result-deploy." + correlationId, event);
    }

//    public void publishDeployUpdatedEvent(UUID environmentId) {
//        DeployEvent event = new DeployEvent(environmentId, "UPDATED");
//        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "result-deploy.updated", event);
//    }
//
//    public void publishDeployDeletedEvent(UUID environmentId) {
//        DeployEvent event = new DeployEvent(environmentId, "DELETED");
//        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE_NAME, "result-deploy.deleted", event);
//    }
}