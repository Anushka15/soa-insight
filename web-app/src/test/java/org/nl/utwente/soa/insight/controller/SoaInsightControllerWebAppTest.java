package org.nl.utwente.soa.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.nl.utwente.soa.insight.models.*;
import org.nl.utwente.soa.insight.models.Module;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class SoaInsightControllerWebAppTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String mockToken = "Bearer mock-jwt-token";

    @Autowired
    JdbcTemplate jdbcTemplate;
    @Test
    void testGetAllCourses() throws Exception {
        UUID courseId = UUID.randomUUID();
        Course course = new Course();
        course.setId(courseId);
        course.setTitle("Intro to AI");
        course.setDescription("Basics of AI and ML");
        course.setThumbnail("ai.jpg");
        course.setInstructorId(UUID.randomUUID());
        course.setCreatedAt(OffsetDateTime.now());
        course.setUpdatedAt(OffsetDateTime.now());

        // Because the controller returns List<Course> from List.class,
        // we must suppress unchecked warnings and cast.
        @SuppressWarnings("unchecked")
        List<Course> courseList = List.of(course);

        ResponseEntity<List> response = new ResponseEntity<>(courseList, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("http://nginx/api/service-courses/courses"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(List.class)
        )).thenReturn(response);

        mockMvc.perform(get("/api/get-all-courses")
                        .header("Authorization", "Bearer mock-jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Intro to AI"))
                .andExpect(jsonPath("$[0].description").value("Basics of AI and ML"));
    }


    @Test
    void testGetAllUsers() throws Exception {
        User user = new User();
        UUID userId = UUID.randomUUID();
        user.setId(userId);
        user.setUserName("user1");
        user.setFirstName("user1");
        user.setLastName("user1");
        user.setEmail("user1@example.com");
        user.setPassword("secret");
        user.setRole(Role.ADMIN);
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        RestResponse<User> sampleResponse = new RestResponse<>();
        sampleResponse.setContent(List.of(user));

        when(restTemplate.getForObject(eq("http://nginx/api/service-users/users"), eq(RestResponse.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("user1@example.com"));
    }

    @Test
    void testGetAllLessonsForCourseId() throws Exception {
        UUID courseId = UUID.randomUUID();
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
        RestResponse<Lesson> restResponse = new RestResponse<>();
        restResponse.setContent(List.of(lesson));

        ResponseEntity<RestResponse<Lesson>> responseEntity =
                new ResponseEntity<>(restResponse, HttpStatus.OK);


        when(restTemplate.exchange(
                eq("http://nginx/api/service-lessons/" + courseId + "/lessons"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<RestResponse<Lesson>>>any()
        )).thenReturn(responseEntity);


    }

    @Test
    void testGetModulesByLessonId() throws Exception {
        UUID courseId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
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

        RestResponse<Module> restResponse = new RestResponse<>();
        restResponse.setContent(List.of(module));

        ResponseEntity<RestResponse<Module>> responseEntity =
                new ResponseEntity<>(restResponse, HttpStatus.OK);


        when(restTemplate.exchange(
                eq("http://nginx/api/service-modules/" + lessonId + "/modules"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                ArgumentMatchers.<ParameterizedTypeReference<RestResponse<Module>>>any()
        )).thenReturn(responseEntity);


    }

    @Test
    void testRunningInstances() throws Exception {
        UUID userId = UUID.randomUUID();
        String deployedIp = "ABC";
        Integer deployedPort = 8080;
        UUID environmentId = UUID.randomUUID();
        List<UserDeployedEnvironment> mockList = List.of(new UserDeployedEnvironment(userId,deployedIp,deployedPort,environmentId));
        ResponseEntity<List<UserDeployedEnvironment>> responseEntity = new ResponseEntity<>(mockList, HttpStatus.OK);

        ResponseEntity<List> mockResponse = new ResponseEntity<>(mockList, HttpStatus.OK);

        when(restTemplate.exchange(
                eq("http://nginx/api/service-users/running-instances"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(List.class)
        )).thenReturn(mockResponse);

        mockMvc.perform(get("/api/running-instances")
                        .header("Authorization", "Bearer mock-jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deployedIp").value("ABC"));
    }

    @Test
    void testRestartInstance() throws Exception {
        Long instanceId = 42L;
        String mockJwt = "Bearer mock-jwt";

        String targetUrl = "http://nginx/api/users/restart-instance/" + instanceId;
        ResponseEntity<String> mockResponse = new ResponseEntity<>("Success", HttpStatus.OK);

        when(restTemplate.exchange(
                eq(targetUrl),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(mockResponse);

        mockMvc.perform(post("/api/restart-instance/{instanceId}", instanceId)
                        .header("Authorization", mockJwt))
                .andExpect(status().isOk())
                .andExpect(content().string("Instance restarted successfully!"));
    }

    @Test
    void testTerminateInstance() throws Exception {
        Long instanceId = 123L;
        String mockJwt = "Bearer mock-jwt";

        String url = "http://nginx/api/users/terminate-instance/" + instanceId;
        ResponseEntity<String> mockResponse = new ResponseEntity<>("Success", HttpStatus.OK);

        when(restTemplate.exchange(
                eq(url),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(mockResponse);

        mockMvc.perform(post("/api/terminate-instance/{instanceId}", instanceId)
                        .header("Authorization", mockJwt))
                .andExpect(status().isOk())
                .andExpect(content().string("Instance terminated successfully!"));
    }

    @Test
    void testDeployEnvironment() throws Exception {
        UUID moduleId = UUID.randomUUID();
        String mockJwt = "Bearer mock-jwt";

        String jsonRequest = "\"" + moduleId + "\"";

        ResponseEntity<String> mockResponse = new ResponseEntity<>("Deployed", HttpStatus.OK);

        when(restTemplate.exchange(
                eq("http://nginx/api/service-users/associate-instance"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(mockResponse);


        mockMvc.perform(post("/api/deploy-environment")
                        .header("Authorization", "Bearer mock-jwt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moduleId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("Deployed"));

    }




}
