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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-lessons")
public class SoaInsightControllerLessons {

    @Autowired
    private LessonRepository lessonRepository;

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

    @DeleteMapping("/{lessonId}")
    public void deleteLesson(@PathVariable UUID lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found"));

        lessonRepository.delete(lesson);
    }
}