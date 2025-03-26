package com.example.controller;

import com.example.messaging.DeployEventProducer;
import com.example.models.Module;
import com.example.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-modules")
class SoaInsightControllerModules {

    private final ModuleRepository moduleRepository;
    private final DeployEventProducer deployEventProducer;

    @Autowired
    public SoaInsightControllerModules(ModuleRepository moduleRepository, DeployEventProducer deployEventProducer) {
        this.moduleRepository = moduleRepository;
        this.deployEventProducer = deployEventProducer;
    }

    @GetMapping("/get-all-modules")
    public List<Module> getAllModules() {

        return moduleRepository.findAll();
    }

    @GetMapping("/test-deploy-event")
    public String testDeployEvent() {
        deployEventProducer.publishDeployCreatedEvent(1);
        return "Done.";
    }

}