package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.models.*;
import org.nl.utwente.soa.insight.models.Module;
import org.springframework.beans.factory.annotation.Autowired;
import org.nl.utwente.soa.insight.models.*;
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

    private RestTemplate restTemplate;

    @Autowired
    public SoaInsightControllerWebAppApi(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses(@RequestHeader("Authorization") String authHeader) {

        try {
            String url = "http://nginx/api/service-courses/courses";

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<?> entity = new HttpEntity<>(headers);

            ResponseEntity<List> courseResponse = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    List.class
            );

            List<Course> courses = courseResponse.getBody();


            return courses;


        } catch (Exception e) {
            System.err.println("Detailed error: " + e.getMessage());
            throw e;
        }

//    String url = "http://nginx/api/service-courses/courses";
//    RestResponse<Course> courseResponse = restTemplate.getForObject(url, RestResponse.class);
//    return courseResponse.getContent();


    }


    @GetMapping("/users")
    public List<User> get_all_users() {
        String url = "http://nginx/api/service-users/users";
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
            String url = "http://nginx/api/service-users/running-instances";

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
            String url = "http://nginx/api/service-users/restart-instance/" + instanceId;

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
            String url = "http://nginx/api/service-users/terminate-instance/" + instanceId;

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
            AssociateInstanceRequest requestBody = new AssociateInstanceRequest(authHeader, moduleId);

            // Set up headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<AssociateInstanceRequest> entity = new HttpEntity<>(requestBody, headers);

            // Make the request and capture the response
            ResponseEntity<String> response = restTemplate.exchange(
                    "http://nginx/api/service-users/associate-instance",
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

    @GetMapping("/get-user-info/{userId}")
    public User getUserInfo(@PathVariable UUID userId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-users/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<User> userResponse = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                User.class
        );

        return userResponse.getBody();
    }

    @PutMapping("/update-user/{userId}")
    public ResponseEntity<User> updateUser(
            @PathVariable UUID userId,
            @RequestBody UserUpdateRequest user,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-users/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<UserUpdateRequest> entity = new HttpEntity<>(user, headers);

        ResponseEntity<Object> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Object.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }
    @DeleteMapping("/delete-user/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable UUID userId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-users/" + userId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return response;
    }

    // Create Course
    @PostMapping("/create-course")
    public ResponseEntity<Course> createCourse(@RequestBody CourseRequest courseRequest, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-courses/courses";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        Course course = new Course();
        course.setTitle(courseRequest.getTitle());
        course.setDescription(courseRequest.getDescription());
        course.setThumbnail(courseRequest.getThumbnail());

        HttpEntity<Course> entity = new HttpEntity<>(course, headers);

        ResponseEntity<Course> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Course.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Get Course by ID
    @GetMapping("/get-course/{courseId}")
    public Course getCourseById(@PathVariable UUID courseId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-courses/" + courseId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Course> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Course.class
        );

        return response.getBody();
    }

    // Update Course
    @PutMapping("/update-course/{courseId}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable UUID courseId,
            @RequestBody CourseRequest courseRequest,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-courses/" + courseId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<CourseRequest> entity = new HttpEntity<>(courseRequest, headers);

        ResponseEntity<Course> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Course.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Delete Course
    @DeleteMapping("/delete-course/{courseId}")
    public ResponseEntity<String> deleteCourse(@PathVariable UUID courseId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-courses/" + courseId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Create Lesson
    @PostMapping("/create-lesson/{courseId}")
    public ResponseEntity<Lesson> createLesson(
            @PathVariable UUID courseId,
            @RequestBody LessonRequest lessonRequest,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-lessons/" + courseId + "/lessons";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        Lesson lesson = new Lesson();
        lesson.setTitle(lessonRequest.getTitle());
        lesson.setDescription(lessonRequest.getDescription());
        lesson.setNumber(lessonRequest.getNumber());
        lesson.setCourseId(courseId);
        HttpEntity<Lesson> entity = new HttpEntity<>(lesson, headers);

        ResponseEntity<Lesson> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Lesson.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Get Lesson by ID
    @GetMapping("/get-lesson/{lessonId}")
    public Lesson getLessonById(@PathVariable UUID lessonId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-lessons/" + lessonId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Lesson> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Lesson.class
        );

        return response.getBody();
    }

    // Update Lesson
    @PutMapping("/update-lesson/{lessonId}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable UUID lessonId,
            @RequestBody LessonRequest lesson,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-lessons/" + lessonId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<LessonRequest> entity = new HttpEntity<>(lesson, headers);

        ResponseEntity<Lesson> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Lesson.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Delete Lesson
    @DeleteMapping("/delete-lesson/{lessonId}")
    public ResponseEntity<String> deleteLesson(@PathVariable UUID lessonId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-lessons/" + lessonId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Create Module
    @PostMapping("/create-module/{lessonId}")
    public ResponseEntity<Module> createModule(
            @PathVariable UUID lessonId,
            @RequestBody ModuleRequest moduleRequest,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-modules/" + lessonId + "/modules";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        Module module = new Module();
        module.setTitle(moduleRequest.getTitle());
        module.setText(moduleRequest.getText());
        module.setEnvironmentId(moduleRequest.getEnvironmentId());
        module.setNumber(moduleRequest.getNumber());
        module.setLessonId(lessonId);
        HttpEntity<Module> entity = new HttpEntity<>(module, headers);

        ResponseEntity<Module> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                Module.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Get Module by ID
    @GetMapping("/get-module/{moduleId}")
    public Module getModuleById(@PathVariable UUID moduleId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-modules/" + moduleId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Module> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Module.class
        );

        return response.getBody();
    }

    // Update Module
    @PutMapping("/update-module/{moduleId}")
    public ResponseEntity<Module> updateModule(
            @PathVariable UUID moduleId,
            @RequestBody ModuleRequest module,
            @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-modules/" + moduleId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<ModuleRequest> entity = new HttpEntity<>(module, headers);

        ResponseEntity<Module> response = restTemplate.exchange(
                url,
                HttpMethod.PUT,
                entity,
                Module.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }

    // Delete Module
    @DeleteMapping("/delete-module/{moduleId}")
    public ResponseEntity<String> deleteModule(@PathVariable UUID moduleId, @RequestHeader("Authorization") String authHeader) {
        String url = "http://nginx/api/service-modules/" + moduleId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.DELETE,
                entity,
                String.class
        );

        return ResponseEntity.status(response.getStatusCode()).build();
    }



}