package com.example.controller;

import com.example.messaging.DeployEventProducer;
import com.example.models.Course;
import com.example.models.RestResponse;
import com.example.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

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

    // make a mapping that received a UUID environmentId
    @PostMapping("/ask-env-instance")
    public void ask_env_instance(@RequestParam UUID envId) {
        deployEventProducer.publishDeployCreatedEvent(envId);

    }

    @GetMapping("/get-all-users")
    public List<User> get_all_users() {
        String url = "http://nginx/api/service-users/get-all-users";
        RestResponse<User> userResponse = restTemplate.getForObject(url, RestResponse.class);
        return userResponse.getContent();
    }
}