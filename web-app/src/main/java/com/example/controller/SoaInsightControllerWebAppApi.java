package com.example.controller;

import com.example.models.*;
import com.example.models.Module;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
class SoaInsightControllerWebAppApi {

    private final RestTemplate restTemplate = new RestTemplate();


    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses() {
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

    @GetMapping("/running-instances")
    public List<UserDeployedEnvironment> running_instances(@RequestHeader ("Authorization") String authHeader) {
        String url = "http://nginx/api/users/running-instances/";
        List<UserDeployedEnvironment> instances = restTemplate.getForObject(url, List.class);
        return instances != null ? instances : List.of();

    }

    @PostMapping("/deploy-environment")
    public ResponseEntity<String> deploy_environment(@RequestBody UUID moduleId, @RequestHeader ("Authorization") String authHeader) {

        AssociateDeployedEnvironmentRequest request = new AssociateDeployedEnvironmentRequest(authHeader, moduleId);
        String result = restTemplate.postForObject("http://nginx/api/users/associate-deployed-environment", request, String.class);

        if (result == null) {
            return ResponseEntity.status(500).body("Failed to associate deployed environment");
        }
        return ResponseEntity.ok(result);
    }


}