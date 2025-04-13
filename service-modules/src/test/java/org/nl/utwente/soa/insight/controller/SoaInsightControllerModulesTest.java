package org.nl.utwente.soa.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nl.utwente.soa.insight.SoaInsightApplicationModules;
import org.nl.utwente.soa.insight.models.Lesson;
import org.nl.utwente.soa.insight.models.Module;
import org.nl.utwente.soa.insight.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = SoaInsightApplicationModules.class,
        properties = "spring.main.allow-bean-definition-overriding=true"
)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
public class SoaInsightControllerModulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ModuleRepository moduleRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID lessonId;

    private UUID courseId;

    private UUID moduleId;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @BeforeEach
    void setUp() {

        moduleRepository.deleteAll();

        courseId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();

        // Inserting a dummy course manually as lesson needs courseID
        jdbcTemplate.update("""
        INSERT INTO courses (id, title, description, thumbnail, instructor_id, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
                courseId, "Test Course", "Used for lesson tests", "thumb.jpg", UUID.randomUUID(), now, now
        );

        lessonId = UUID.randomUUID();

        // Inserting a dummy lesson manually as module needs lessonID
        jdbcTemplate.update("""
        INSERT INTO lessons (id, title, description, number, course_id, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
                lessonId,
                "Lesson 1",
                "HTTP",
                5,
                courseId,
                now,
                now
        );


        Module module = new Module();
        module.setText("Module 1 Description");
        module.setNumber(1);
        module.setTitle("Module 1");
        module.setEnvironmentId(UUID.randomUUID());
        module.setLessonId(lessonId);
        module.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        module.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        module = moduleRepository.save(module);
        moduleId = module.getId();
    }

    @Test
    void testGetModulesByLessonId() throws Exception {
        mockMvc.perform(get("/api/service-modules/{lessonId}/modules", lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Module 1"));
    }

    @Test
    void testPostLessonByCourseId() throws Exception{
        Module newModule = new Module();
        newModule.setText("Module 2 Description");
        newModule.setNumber(2);
        newModule.setTitle("Module 2");
        newModule.setEnvironmentId(UUID.randomUUID());
        newModule.setLessonId(lessonId);
        newModule.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        newModule.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));

        mockMvc.perform(post("/api/service-modules/{lessonId}/modules", lessonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper()
                                .registerModule(new JavaTimeModule())
                                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .writeValueAsString(newModule)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetModulesById() throws Exception {
        mockMvc.perform(get("/api/service-modules/{moduleId}", moduleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Module 1"));
    }

    @Test
    void testUpdateModule() throws Exception {
        Module updatedModule = new Module();
        updatedModule.setTitle("Module 1 New");
        updatedModule.setText("New additions to Module 1");

        mockMvc.perform(put("/api/service-modules/" + moduleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(updatedModule)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Module 1 New"));
    }

    @Test
    void testDeleteModule() throws Exception {
        mockMvc.perform(delete("/api/service-modules/" + moduleId))
                .andExpect(status().isOk());

        assertThat(moduleRepository.findById(moduleId)).isEmpty();
    }
}
