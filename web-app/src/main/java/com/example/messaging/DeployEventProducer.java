package com.example.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DeployEventProducer {

    private static final Logger logger = LoggerFactory.getLogger(DeployEventProducer.class);

    private final RabbitAdmin rabbitAdmin;
    private final RabbitTemplate rabbitTemplate;
    private final DynamicResultDeployListener dynamicListener;

    @Autowired
    public DeployEventProducer(RabbitAdmin rabbitAdmin, RabbitTemplate rabbitTemplate, DynamicResultDeployListener dynamicListener) {
        this.rabbitAdmin = rabbitAdmin;
        this.rabbitTemplate = rabbitTemplate;
        this.dynamicListener = dynamicListener;
    }

    public void publishDeployCreatedEvent(UUID environmentId, UUID correlationId) {
        logger.info("Publishing deploy created event for environmentId: {} with correlationId: {}", environmentId, correlationId);

        // Create a dedicated result queue for this deployment
        String resultQueueName = "result-deploy-" + correlationId;
        Queue resultQueue = new Queue(resultQueueName, false, true, true);
        rabbitAdmin.declareQueue(resultQueue);

        // Bind queue to exchange
        Binding binding = BindingBuilder.bind(resultQueue)
                .to(new TopicExchange("soa-insight-exchange"))
                .with("result-deploy." + correlationId);
        rabbitAdmin.declareBinding(binding);

        // Create a listener for the result queue
        ResultDeployEventConsumer resultDeployEventConsumer = new ResultDeployEventConsumer(rabbitAdmin);
        dynamicListener.createListener(resultQueueName, resultDeployEventConsumer, "receiveDeployEvent");

        // Send the deployment event
        DeployEvent event = new DeployEvent(environmentId, "CREATED", correlationId);
        event.setResultQueue(resultQueueName);
        rabbitTemplate.convertAndSend("soa-insight-exchange", "deploy.created", event);
    }
}