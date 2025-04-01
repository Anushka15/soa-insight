package com.example.messaging;

import com.example.controller.WebSocketController;
import com.example.models.DeploymentStatus;
import com.example.models.TEMPORARYDEMORunningInstancesMap;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ResultDeployEventConsumer {
//    private final WebSocketController webSocketController;
    private final RabbitAdmin rabbitAdmin;

//    @Autowired
    public ResultDeployEventConsumer(RabbitAdmin rabbitAdmin) {
//        this.webSocketController = webSocketController;
        this.rabbitAdmin = rabbitAdmin;
    }


//    @RabbitListener(bindings = @QueueBinding(
//            value = @Queue(value = "", durable = "false", autoDelete = "true", exclusive = "true"),
//            exchange = @Exchange(value = "soa-insight-exchange", type = "topic"),
//            key = "result-deploy.*"
//    ))
    public void receiveDeployEvent(ResultDeployEvent event) {
        // log the queue name
        // Process event
        DeploymentStatus status = new DeploymentStatus();
        status.setStatus("COMPLETED");
        status.setEnvironmentId(event.getEnvironmentId());
        status.setIpAddress(event.getResult_ip());
        status.setPort(event.getResult_port());
        status.setCorrelationId(event.getCorrelationId());
        System.out.println(status.toString());

        //webSocketController.sendDeploymentStatus(status);

        TEMPORARYDEMORunningInstancesMap.runningInstancesMap.put(status.getCorrelationId(), status);

        // Clean up the queue after processing
        if (rabbitAdmin.getQueueProperties(event.getQueueName()) != null) {
            rabbitAdmin.deleteQueue(event.getQueueName());
        } else {
            System.out.println("Queue " + event.getQueueName() + " does not exist.");
        }
    }
}