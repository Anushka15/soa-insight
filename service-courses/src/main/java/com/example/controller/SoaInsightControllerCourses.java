package com.example.controller;

import com.example.models.Course;
import com.example.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-courses")
class SoaInsightControllerCourses {

    @Autowired
    private CourseRepository moduleRepository;

    @GetMapping("/get-all-courses")
    public List<Course> getAllCourses() {
        // log the request
        System.out.println("Request received to get all courses");
        // print the result
        System.out.println(moduleRepository.findAll());
        return moduleRepository.findAll();
    }

    @PostMapping("/courses")
    public Course createCourse(@RequestBody Course course) {
        return moduleRepository.save(course);
    }
}