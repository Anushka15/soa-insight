package com.example.controller;

import com.example.exceptions.ResourceNotFoundException;
import com.example.models.Module;
import com.example.models.ModuleRequest;
import com.example.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-modules")
public class SoaInsightControllerModules {

    @Autowired
    private ModuleRepository moduleRepository;

    @GetMapping("/{lessonId}/modules")
    public List<Module> getModulesByLessonId(@PathVariable UUID lessonId) {
        return moduleRepository.findByLessonId(lessonId);
    }

    @PostMapping("/{lessonId}/modules")
    public Module createModule(@PathVariable UUID lessonId, @RequestBody Module module) {
        module.setLessonId(lessonId);
        return moduleRepository.save(module);
    }

    @GetMapping("/{moduleId}")
    public Module getModuleById(@PathVariable UUID moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));
    }

    @PutMapping("/{moduleId}")
    public Module updateModule(@PathVariable UUID moduleId, @RequestBody ModuleRequest moduleDetails) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));

        module.setTitle(moduleDetails.getTitle());
        module.setText(moduleDetails.getText());
        module.setEnvironmentId(moduleDetails.getEnvironmentId());
        module.setNumber(moduleDetails.getNumber());

        return moduleRepository.save(module);
    }

    @DeleteMapping("/{moduleId}")
    public void deleteModule(@PathVariable UUID moduleId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));

        moduleRepository.delete(module);
    }
}