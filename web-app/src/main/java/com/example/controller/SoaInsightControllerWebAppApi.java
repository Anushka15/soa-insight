package com.example.controller;

import com.example.messaging.DeployEventProducer;
import com.example.models.*;
import com.example.models.Module;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
class SoaInsightControllerWebAppApi {

    private final RestTemplate restTemplate = new RestTemplate();

    private final DeployEventProducer deployEventProducer;

    @Autowired
    public SoaInsightControllerWebAppApi(DeployEventProducer deployEventProducer) {
        this.deployEventProducer = deployEventProducer;
    }

    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses() {

        // make a request to : http://nginx/api/service-courses/get-all-courses
        // and return the response
        String url = "http://nginx/api/service-courses/courses";
        RestResponse<Course> courseResponse = restTemplate.getForObject(url, RestResponse.class);
        return courseResponse.getContent();
    }


    @GetMapping("/get-all-users")
    public List<User> get_all_users() {
        String url = "http://nginx/api/users/get-all-users";
        RestResponse<User> userResponse = restTemplate.getForObject(url, RestResponse.class);
        return userResponse.getContent();
    }

    @GetMapping("/get-lessons/{courseId}")
    public List<Lesson> getLessonByCourseId(@PathVariable UUID courseId) {
        String url = "http://nginx/api/service-lessons/" + courseId + "/lessons";
        List<Lesson> lessonResponse = restTemplate.getForObject(url, List.class);
        return lessonResponse;
    }

    @GetMapping("/get-modules/{lessonId}")
    public List<Module> getModulesByLessonId(@PathVariable UUID lessonId) {
        String url = "http://nginx/api/service-modules/" + lessonId + "/modules";
        List<Module> moduleResponse = restTemplate.getForObject(url, List.class);
        return moduleResponse;
    }

    @GetMapping("/running-instance/{correlationId}")
    public DeploymentStatus running_instances(@PathVariable UUID correlationId) {

        return TEMPORARYDEMORunningInstancesMap.runningInstancesMap.get(correlationId);

    }

    @GetMapping("/deploy-environment/{moduleId}")
    public ResponseEntity<UUID> deploy_environment(@PathVariable UUID moduleId) {
        UUID correlationId = UUID.randomUUID();
        Module module = restTemplate.getForObject("http://nginx/api/service-modules/" + moduleId, Module.class);
        UUID envId = module.getEnvironmentId();
        deployEventProducer.publishDeployCreatedEvent(envId, correlationId);
        return ResponseEntity.ok(correlationId);
    }


}