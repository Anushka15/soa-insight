package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.models.CourseRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nl.utwente.soa.controller.SoaInsightApplicationCourses;
import org.nl.utwente.soa.controller.controller.SoaInsightControllerCourses;
import org.nl.utwente.soa.controller.repository.CourseRepository;
import org.nl.utwente.soa.insight.models.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SoaInsightApplicationCourses.class)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class SoaInsightControllerCoursesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    private UUID courseId;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();

        Course course = new Course();
        course.setTitle("Intro to AI");
        course.setDescription("Basics of AI and ML");
        course.setThumbnail("ai.jpg");
        course.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        course.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        course.setInstructorId(UUID.randomUUID());


        course = courseRepository.save(course);
        courseId = course.getId();
    }

    @Test
    void testGetAllCourses() throws Exception {
        mockMvc.perform(get("/api/service-courses/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Intro to AI"));
    }

    @Test
    void testCreateCourse() throws Exception {
        Course newCourse = new Course();
        newCourse.setTitle("New Course");
        newCourse.setDescription("Cool stuff");
        newCourse.setThumbnail("thumb.jpg");
        newCourse.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        newCourse.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        newCourse.setInstructorId(UUID.randomUUID());

        mockMvc.perform(post("/api/service-courses/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper()
                                .registerModule(new JavaTimeModule())
                                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .writeValueAsString(newCourse)))
                .andExpect(status().isOk());

    }

    @Test
    void testGetCourseById() throws Exception {
        mockMvc.perform(get("/api/service-courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Intro to AI"));
    }

    @Test
    void testUpdateCourse() throws Exception {
        CourseRequest updated = new CourseRequest();
        updated.setTitle("Advanced AI");
        updated.setDescription("Deep dive");
        updated.setThumbnail("new.jpg");

        mockMvc.perform(put("/api/service-courses/" + courseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Advanced AI"));
    }

    @Test
    void testDeleteCourse() throws Exception {
        mockMvc.perform(delete("/api/service-courses/" + courseId))
                .andExpect(status().isOk());

        assertThat(courseRepository.findById(courseId)).isEmpty();
    }
}
