package com.example.messaging;

import com.example.models.BasicDeployedEnvironment;
import com.example.models.Environment;
import com.example.repository.EnvironmentsRepository;
import com.example.service.DeploymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Random;

@Component
public class DeployEventConsumer {

    private final ResultDeployEventProducer resultDeployEventProducer;
    private final DeploymentService deploymentService;
    private final EnvironmentsRepository environmentsRepository;

    @Autowired
    public DeployEventConsumer(ResultDeployEventProducer resultDeployEventProducer, DeploymentService deploymentService, EnvironmentsRepository environmentsRepository) {
        this.resultDeployEventProducer = resultDeployEventProducer;
        this.deploymentService = deploymentService;
        this.environmentsRepository = environmentsRepository;
    }

    @RabbitListener(queues = "deploy-events")
    public void receiveDeployEvent(DeployEvent event) {
        Random random = new Random();

        System.out.println("Received course event: " + event.getEventType() +
                " (ID: " + event.getEnvironmentId() + ")");


        switch (event.getEventType()) {
            case "CREATED":
                Environment environment = environmentsRepository.findById(event.getEnvironmentId()).orElse(null);
                if (environment != null) {
                    System.out.println("Creating instance...");
                    BasicDeployedEnvironment basicDeployedEnvironment = deploymentService.deploy(environment);
                    resultDeployEventProducer.publishDeployCreatedEvent(
                            event.getEnvironmentId(),
                            basicDeployedEnvironment,
                            event.getCorrelationId(),
                            event.getResultQueue());
                }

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