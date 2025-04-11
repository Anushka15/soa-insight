package com.example.controller;

import com.example.models.*;
import com.example.models.Module;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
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
        try {
            String url = "http://nginx/api/service-courses/courses";
            return restTemplate.getForObject(url, List.class);
        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }
    }

    @GetMapping("/get-lessons/{courseId}")
    public List<Lesson> getLessonByCourseId(@PathVariable UUID courseId) {
        try {
            String url = "http://nginx/api/service-lessons/" + courseId + "/lessons";
            return restTemplate.getForObject(url, List.class);
        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }
    }

    @GetMapping("/get-modules/{lessonId}")
    public List<Module> getModulesByLessonId(@PathVariable UUID lessonId) {
        try {
            String url = "http://nginx/api/service-modules/" + lessonId + "/modules";
            return restTemplate.getForObject(url, List.class);
        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }
    }


    @GetMapping("/running-instances")
    public List<UserDeployedEnvironment> get_running_instances() {
        String url = "http://nginx/api/service-users/running-instances";
        List<UserDeployedEnvironment> result = restTemplate.getForObject(url, List.class);
        return result;
    }

    @GetMapping("/restarted-instance/{instanceId}")
    public ResponseEntity<String> get_restarted_instance(@PathVariable Long instanceId) {
        String url = "http://nginx/api/service-users/restarted-instance/" + instanceId;
        String result = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/terminate-instance/{instanceId}")
    public ResponseEntity<String> terminate_instance(@PathVariable Long instanceId) {
        String url = "http://nginx/api/service-users/terminate-instance/" + instanceId;
        String result = restTemplate.postForObject(url, null, String.class);
        return ResponseEntity.ok(result);
    }


    @GetMapping("/users")
    public List<User> get_all_users() {
        String url = "http://nginx/api/service-users/users";
        RestResponse<User> userResponse = restTemplate.getForObject(url, RestResponse.class);
        return userResponse.getContent();
    }



    @PostMapping("/deploy-environment")
    public ResponseEntity<String> deploy_environment(@RequestBody String moduleIdString, @CookieValue("jwt") String token) {
        try {
            // Extract moduleId from the JSON
            UUID moduleId = UUID.fromString(moduleIdString);

            // Create the proper request object
            AssociateInstanceRequest requestBody = new AssociateInstanceRequest(token, moduleId);

            // Make the request and capture the response
            String url = "http://nginx/api/service-users/associate-instance";
            String response = restTemplate.postForObject(url, null, String.class);

            if (response == null) {
                return ResponseEntity.status(500).body("Failed to deploy environment");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error deploying environment: " + e.getMessage());
            return ResponseEntity.status(500).body("Failed to associate deployed environment: " + e.getMessage());
        }
    }


}