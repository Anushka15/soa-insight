package com.example.controller;

import com.example.models.Course;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/service-courses")
class SoaInsightControllerCourses {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Service Courses";
    }

    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses() {

        return Arrays.asList(
                new Course(1, "Course 1", "Description of Course 1"),
                new Course(2, "Course 2", "Description of Course 2"),
                new Course(3, "Course 3", "Description of Course 3")
        );
    }

}