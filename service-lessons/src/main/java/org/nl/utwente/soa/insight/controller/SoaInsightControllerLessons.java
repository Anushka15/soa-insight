package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.exceptions.ResourceNotFoundException;
import org.nl.utwente.soa.insight.models.Lesson;
import org.nl.utwente.soa.insight.repository.LessonRepository;
import org.nl.utwente.soa.insight.exceptions.ResourceNotFoundException;
import org.nl.utwente.soa.insight.models.Lesson;
import org.nl.utwente.soa.insight.models.LessonRequest;
import org.nl.utwente.soa.insight.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-lessons")
public class SoaInsightControllerLessons {

    @Autowired
    private LessonRepository lessonRepository;

    private RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/{courseId}/lessons")
    public List<Lesson> getLessonsByCourseId(@PathVariable UUID courseId) {
        return lessonRepository.findByCourseId(courseId);
    }

    @PostMapping("/{courseId}/lessons")
    public Lesson createLesson(@PathVariable UUID courseId, @RequestBody Lesson lesson) {
        lesson.setCourseId(courseId);
        return lessonRepository.save(lesson);
    }

    @GetMapping("/{lessonId}")
    public Lesson getLessonById(@PathVariable UUID lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));
    }

    @PutMapping("/{lessonId}")
    public Lesson updateLesson(@PathVariable UUID lessonId, @RequestBody LessonRequest lessonDetails) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        lesson.setTitle(lessonDetails.getTitle());
        lesson.setDescription(lessonDetails.getDescription());
        lesson.setNumber(lessonDetails.getNumber());

        return lessonRepository.save(lesson);
    }

    @DeleteMapping("/{courseId}/lessons")
    public void deleteLessonsByCourseId(@PathVariable UUID courseId) {
        List<Lesson> lessons = lessonRepository.findByCourseId(courseId);
        for (Lesson lesson : lessons) {
            deleteLesson(lesson.getId());
        }
    }


    @DeleteMapping("/{lessonId}")
    public void deleteLesson(@PathVariable UUID lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        // Delete associated modules first
        try {
            restTemplate.delete("http://nginx/api/service-modules/" + lessonId + "/modules");
        } catch (Exception e) {
            // Log the error but continue with lesson deletion
            System.err.println("Error deleting associated modules: " + e.getMessage());
        }

        lessonRepository.delete(lesson);
    }
}