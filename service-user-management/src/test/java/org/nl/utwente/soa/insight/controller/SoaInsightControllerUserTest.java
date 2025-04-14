package org.nl.utwente.soa.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nl.utwente.soa.insight.SoaInsightApplicationUser;
import org.nl.utwente.soa.insight.models.Role;
import org.nl.utwente.soa.insight.models.User;
import org.nl.utwente.soa.insight.models.UserUpdateRequest;
import org.nl.utwente.soa.insight.repository.UserRepository;
import org.nl.utwente.soa.insight.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
public class SoaInsightControllerUserTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private UUID testUserId;

    private String adminToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUserName("user1");
        user.setFirstName("user1");
        user.setLastName("user1");
        user.setEmail("user1@example.com");
        user.setPassword("secret");
        user.setRole(Role.STUDENT);
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());

        testUserId = userRepository.save(user).getId();

        User adminUser = new User();
        UUID adminUserId = UUID.randomUUID();
        adminUser.setId(adminUserId);
        adminUser.setUserName("admin");
        adminUser.setFirstName("admin");
        adminUser.setLastName("admin");
        adminUser.setEmail("admin@example.com");
        adminUser.setPassword("admin");
        adminUser.setRole(Role.ADMIN);
        adminUser.setCreatedAt(OffsetDateTime.now());
        adminUser.setUpdatedAt(OffsetDateTime.now());
        adminUserId = userRepository.save(adminUser).getId();

        adminToken = JwtUtil.generateToken(adminUserId, Role.ADMIN);
        System.out.println("Generated admin token " + adminToken + " for id " + adminUserId);
    }

    @Test
    void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/api/service-users/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("user1@example.com"));
    }

    @Test
    void testGetUserById() throws Exception {
        // display the whole db for debug
        userRepository.findAll().forEach(user -> {
            System.out.println("User: " + user.toString());
        });
        mockMvc.perform(get("/api/service-users/{userId}", testUserId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("user1"));
    }

    @Test
    void testUpdateUser() throws Exception {
        UserUpdateRequest updated = new UserUpdateRequest();
        updated.setFirstName("Updated");
        updated.setLastName("Name");
        updated.setEmail("updated@example.com");
        updated.setUserName("Updated");
        updated.setRole("STUDENT");

        mockMvc.perform(put("/api/service-users/{userId}", testUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/service-users/{userId}", testUserId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }




}
