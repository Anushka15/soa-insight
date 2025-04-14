package org.nl.utwente.soa.controller.controller;

import org.nl.utwente.soa.controller.exceptions.ResourceNotFoundException;
import org.nl.utwente.soa.controller.repository.CourseRepository;
import org.nl.utwente.soa.insight.models.Course;

import org.nl.utwente.soa.insight.models.Course;
import org.nl.utwente.soa.insight.models.CourseRequest;
import org.nl.utwente.soa.controller.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-courses")
public class SoaInsightControllerCourses {

    @Autowired
    private CourseRepository courseRepository;


    private RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/courses")
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    @PostMapping("/courses")
    public Course createCourse(@RequestBody Course course) {
        return courseRepository.save(course);
    }

    @GetMapping("/{courseId}")
    public Course getCourseById(@PathVariable UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    @PutMapping("/{courseId}")
    public Course updateCourse(@PathVariable UUID courseId, @RequestBody CourseRequest courseDetails) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setTitle(courseDetails.getTitle());
        course.setDescription(courseDetails.getDescription());
        course.setThumbnail(courseDetails.getThumbnail());

        return courseRepository.save(course);
    }

    @DeleteMapping("/{courseId}")
    public void deleteCourse(@PathVariable UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        // Delete associated lessons first
        try {
            restTemplate.delete("http://nginx/api/service-lessons/" + courseId + "/lessons");
        } catch (Exception e) {
            // Log the error but continue with course deletion
            System.err.println("Error deleting associated lessons: " + e.getMessage());
        }

        courseRepository.delete(course);
    }
}