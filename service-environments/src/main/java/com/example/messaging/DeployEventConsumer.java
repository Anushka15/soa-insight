package com.example.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DeployEventConsumer {

    private final ResultDeployEventProducer resultDeployEventProducer;

    @Autowired
    public DeployEventConsumer(ResultDeployEventProducer resultDeployEventProducer) {
        this.resultDeployEventProducer = resultDeployEventProducer;
    }

    @RabbitListener(queues = "deploy-events")
    public void receiveDeployEvent(DeployEvent event) {
        System.out.println("Received course event: " + event.getEventType() + 
                           " (ID: " + event.getEnvironmentId() + ")");
        
        switch (event.getEventType()) {
            case "CREATED":
                System.out.println("Creating instance...");
                // TODO
                resultDeployEventProducer.publishDeployCreatedEvent(event.getEnvironmentId(), "0.0.0.0", 1337);

                // notificationService.notifyUsersAboutNewCourse(event);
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