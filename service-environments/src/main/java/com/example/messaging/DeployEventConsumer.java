package com.example.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Random;

@Component
public class DeployEventConsumer {

    private final ResultDeployEventProducer resultDeployEventProducer;

    @Autowired
    public DeployEventConsumer(ResultDeployEventProducer resultDeployEventProducer) {
        this.resultDeployEventProducer = resultDeployEventProducer;
    }

    @RabbitListener(queues = "deploy-events")
    public void receiveDeployEvent(DeployEvent event) {
        Random random = new Random();

        System.out.println("Received course event: " + event.getEventType() +
                " (ID: " + event.getEnvironmentId() + ")");

        switch (event.getEventType()) {
            case "CREATED":
                System.out.println("Creating instance...");
                resultDeployEventProducer.publishDeployCreatedEvent(
                        event.getEnvironmentId(),
                        "0.0.0.0",
                        random.nextInt(3000)+5000,
                        event.getCorrelationId(),
                        event.getResultQueue());
                break;
            case "UPDATED":
                // notificationService.notifyUsersAboutCourseUpdate(event);
                break;
            case "DELETED":
                // notificationService.notifyUsersAboutCourseRemoval(event);
                break;
        }
    }
}