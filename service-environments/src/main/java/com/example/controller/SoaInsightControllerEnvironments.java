package com.example.controller;


import com.example.service.DeploymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-environments")
class SoaInsightControllerEnvironments {
    @Autowired
    private DeploymentService deploymentService;

    @PostMapping("/{imageName}")
    public String deployImage(@PathVariable String imageName) {
        return deploymentService.deployImage(imageName);
    }

    @DeleteMapping("/{deploymentName}")
    public String deleteDeployment(@PathVariable String deploymentName) {
        return deploymentService.deleteDeployment(deploymentName);
    }
}