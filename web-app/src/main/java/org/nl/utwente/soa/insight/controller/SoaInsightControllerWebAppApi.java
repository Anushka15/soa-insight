package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.models.*;
import org.nl.utwente.soa.insight.models.Module;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private RestTemplate restTemplate;


    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses(@RequestHeader("Authorization") String authHeader) {

        try {
            System.out.println("Auth header: " + authHeader);
            String url = "http://nginx/api/service-courses/courses";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);



            ResponseEntity<RestResponse<Course>> courseResponse = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<RestResponse<Course>>() {}
            );

            RestResponse<Course> coursesResponseBody = courseResponse.getBody();
            if (coursesResponseBody == null) {
                System.out.println("Response body is null");
                return List.of();
            }
            System.out.println("Response body: " + coursesResponseBody.getContent());
            if (coursesResponseBody.getContent() == null) {
                System.out.println("Courses content is null");
                return List.of();
            }
            System.out.println("Courses content: " + coursesResponseBody.getContent());
            // Check if the response body is of the expected type
            if (!(coursesResponseBody.getContent() instanceof List)) {
                System.out.println("Response body is not of type List");
                return List.of();

            }
            // Cast the response body to the expected type
            List<Course> courses = (List<Course>) coursesResponseBody.getContent();
            System.out.println("Courses: " + courses);
            // Return the list of courses

            return courses;


        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }

//    String url = "http://nginx/api/service-courses/courses";
//    RestResponse<Course> courseResponse = restTemplate.getForObject(url, RestResponse.class);
//    return courseResponse.getContent();


    }


    @GetMapping("/get-all-users")
    public List<User> get_all_users() {
        String url = "http://nginx/api/users/get-all-users";
        RestResponse<User> userResponse = restTemplate.getForObject(url, RestResponse.class);
        return userResponse.getContent();


    }

    @GetMapping("/get-lessons/{courseId}")
    public List<Lesson> getLessonByCourseId(@PathVariable UUID courseId, @RequestHeader("Authorization") String authHeader) {

        try {
            String url = "http://nginx/api/service-lessons/" + courseId + "/lessons";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);



            ResponseEntity<List> courseResponse = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<Lesson> lessons = courseResponse.getBody();


            return lessons;


        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }


    }

    @GetMapping("/get-modules/{lessonId}")
    public List<Module> getModulesByLessonId(@PathVariable UUID lessonId, @RequestHeader("Authorization") String authHeader) {

        try {
            String url = "http://nginx/api/service-modules/" + lessonId + "/modules";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<List> moduleRestResponse = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<Module> modules = moduleRestResponse.getBody();


            return modules;


        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }
    }

    @GetMapping("/running-instances")
    public List<UserDeployedEnvironment> running_instances(@RequestHeader("Authorization") String authHeader) {
        try {
            System.out.println("Auth header: " + authHeader);
            String url = "http://nginx/api/users/running-instances";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            // Try with String.class first to see the actual response

            //System.out.println("Response body: " + debugResponse.getBody());

            // Now try with the expected List type
            ResponseEntity<List> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<UserDeployedEnvironment> instances = response.getBody();
            return instances != null ? instances : List.of();
        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }
    }

    @PostMapping("/restart-instance/{instanceId}")
    public ResponseEntity<String> restartInstance(@PathVariable Long instanceId, @RequestHeader("Authorization") String authHeader) {
        try {
            String url = "http://nginx/api/users/restart-instance/" + instanceId;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return ResponseEntity.ok("Instance restarted successfully!");
        } catch (Exception e) {
            System.err.println("Error restarting instance: " + e.getMessage());
            return ResponseEntity.status(500).body("Failed to restart instance: " + e.getMessage());
        }
    }

    @PostMapping("/terminate-instance/{instanceId}")
    public ResponseEntity<String> terminateInstance(@PathVariable Long instanceId, @RequestHeader("Authorization") String authHeader) {
        try {
            String url = "http://nginx/api/users/terminate-instance/" + instanceId;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return ResponseEntity.ok("Instance terminated successfully!");
        } catch (Exception e) {
            System.err.println("Error terminating instance: " + e.getMessage());
            return ResponseEntity.status(500).body("Failed to terminate instance: " + e.getMessage());
        }
    }

    @PostMapping("/deploy-environment")
    public ResponseEntity<String> deploy_environment(@RequestBody String moduleIdString, @RequestHeader("Authorization") String authHeader) {
        try {
            // Extract moduleId from the JSON
            UUID moduleId = UUID.fromString(moduleIdString);

            // Create the proper request object
            AssociateDeployedEnvironmentRequest requestBody = new AssociateDeployedEnvironmentRequest(authHeader, moduleId);

            // Set up headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<AssociateDeployedEnvironmentRequest> entity = new HttpEntity<>(requestBody, headers);

            // Make the request and capture the response
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://nginx/api/users/associate-deployed-environment",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            return response;
        } catch (Exception e) {
            System.err.println("Error deploying environment: " + e.getMessage());
            return ResponseEntity.status(500).body("Failed to associate deployed environment: " + e.getMessage());
        }
    }




}