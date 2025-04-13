package org.nl.utwente.soa.insight.repository;

import org.nl.utwente.soa.insight.models.Module;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ModuleRepository extends JpaRepository<Module, UUID> {
    List<Module> findByLessonId(UUID lessonId);
}