package org.nl.utwente.soa.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nl.utwente.soa.insight.SoaInsightApplicationLessons;
import org.nl.utwente.soa.insight.models.Course;
import org.nl.utwente.soa.insight.models.Lesson;
import org.nl.utwente.soa.insight.repository.LessonRepository;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = SoaInsightApplicationLessons.class,
        properties = "spring.main.allow-bean-definition-overriding=true"
)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
public class SoaInsightControllerLessonsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    LessonRepository lessonRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    private UUID lessonId;

    private UUID courseId;

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    @BeforeEach
    void setUp() {

        lessonRepository.deleteAll();

        courseId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();

        // Inserting a dummy course manually as lesson needs courseID
        jdbcTemplate.update("""
        INSERT INTO courses (id, title, description, thumbnail, instructor_id, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """,
                courseId, "Test Course", "Used for lesson tests", "thumb.jpg", UUID.randomUUID(), now, now
        );

        Lesson lesson = new Lesson();
        lesson.setTitle("Lesson 1");
        lesson.setDescription("HTTP");
        lesson.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        lesson.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        lesson.setNumber(5);
        lesson.setCourseId(courseId);

        lesson = lessonRepository.save(lesson);
        lessonId = lesson.getId();
    }

    @Test
    void testGetLessonsByCourseId() throws Exception {
        mockMvc.perform(get("/api/service-lessons/{courseId}/lessons", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Lesson 1"));
    }

    @Test
    void testPostLessonByCourseId() throws Exception{
        Lesson newLesson = new Lesson();
        newLesson.setTitle("Lesson 2");
        newLesson.setDescription("SOAP");
        newLesson.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        newLesson.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        newLesson.setNumber(5);
        newLesson.setCourseId(courseId);

        mockMvc.perform(post("/api/service-lessons/{courseId}/lessons", courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper()
                                .registerModule(new JavaTimeModule())
                                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .writeValueAsString(newLesson)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetLessonById() throws Exception {
        mockMvc.perform(get("/api/service-lessons/{lessonId}", lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Lesson 1"));
    }

    @Test
    void testUpdateLesson() throws Exception {
        Lesson updatedLesson = new Lesson();
        updatedLesson.setTitle("HTTP new");
        updatedLesson.setDescription("New additions to HTTP");

        mockMvc.perform(put("/api/service-lessons/" + lessonId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(updatedLesson)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("HTTP new"));
    }

    @Test
    void testDeleteLesson() throws Exception {
        mockMvc.perform(delete("/api/service-lessons/" + lessonId))
                .andExpect(status().isOk());

        assertThat(lessonRepository.findById(courseId)).isEmpty();
    }

}
