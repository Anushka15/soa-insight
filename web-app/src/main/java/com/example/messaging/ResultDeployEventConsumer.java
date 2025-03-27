package com.example.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ResultDeployEventConsumer {


    @RabbitListener(queues = "result-deploy-events")
    public void receiveDeployEvent(ResultDeployEvent event) {
        System.out.println("Received course event: " + event.getEventType() + 
                           " (ID: " + event.getEnvironmentId() + ")");
        
        switch (event.getEventType()) {
            case "CREATED":
                System.out.println("Received created instance : " + event.getResult_ip()+":"+event.getResult_port()); // TODO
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