package org.nl.utwente.soa.controller.repository;

import org.nl.utwente.soa.insight.models.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    Page<Course> findByInstructorId(UUID instructorId, Pageable pageable);
}