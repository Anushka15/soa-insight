package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.models.DeploymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {
    
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public WebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendDeploymentStatus(DeploymentStatus status) {
        messagingTemplate.convertAndSend("/topic/deployment/" + status.getCorrelationId(), status);
    }
}