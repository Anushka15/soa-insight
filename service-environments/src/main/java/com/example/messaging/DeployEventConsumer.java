package com.example.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DeployEventConsumer {


    @RabbitListener(queues = "deploy-events")
    public void receiveDeployEvent(DeployEvent event) {
        System.out.println("Received course event: " + event.getEventType() + 
                           " (ID: " + event.getEnvironmentId() + ")");
        
        switch (event.getEventType()) {
            case "CREATED":
                System.out.println("Creating instance..."); // TODO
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