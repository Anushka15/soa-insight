package org.nl.utwente.soa.insight.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nl.utwente.soa.insight.SoaInsightApplicationEnvironments;
import org.nl.utwente.soa.insight.models.Course;
import org.nl.utwente.soa.insight.models.Environment;
import org.nl.utwente.soa.insight.repository.EnvironmentsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = SoaInsightApplicationEnvironments.class,
        properties = "spring.main.allow-bean-definition-overriding=true"
)
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
public class SoaInsightControllerEnvironmentsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EnvironmentsRepository environmentsRepository;

    private UUID environmentId;

    @BeforeEach
    void setUp() {
        environmentsRepository.deleteAll();

        Environment environment = new Environment();
        environment.setName("Test");
        environment.setDescription("Test Environment");
        environment.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        environment.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        environment.setImage("test_image.png");
        environment.setPort(8086);


        environment = environmentsRepository.save(environment);
        environmentId = environment.getId();
    }
}
