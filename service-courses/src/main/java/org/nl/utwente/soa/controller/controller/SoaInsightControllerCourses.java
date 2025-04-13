package org.nl.utwente.soa.controller.controller;

import org.nl.utwente.soa.controller.exceptions.ResourceNotFoundException;
import org.nl.utwente.soa.controller.repository.CourseRepository;
import org.nl.utwente.soa.insight.models.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/service-courses")
public class SoaInsightControllerCourses {

    @Autowired
    private CourseRepository courseRepository;


    @GetMapping("/courses")
    public Page<Course> getCourses(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(required = false) UUID instructorId) {
        Pageable pageable = PageRequest.of(page, size);
        if (instructorId != null) {
            return courseRepository.findByInstructorId(instructorId, pageable);
        } else {
            return courseRepository.findAll(pageable);
        }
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
    public Course updateCourse(@PathVariable UUID courseId, @RequestBody Course courseDetails) {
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

        courseRepository.delete(course);
    }
}