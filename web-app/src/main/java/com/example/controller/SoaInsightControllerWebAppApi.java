package com.example.controller;

import com.example.models.Course;
import com.example.models.CourseResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
class SoaInsightControllerWebAppApi {

    private final RestTemplate restTemplate = new RestTemplate();


    @GetMapping("/get-all-courses")
    public List<Course> get_all_courses() {

        // make a request to : http://nginx/api/service-courses/get-all-courses
        // and return the response
        String url = "http://nginx/api/service-courses/courses";
        CourseResponse courseResponse = restTemplate.getForObject(url, CourseResponse.class);
        return courseResponse.getContent();
    }

}