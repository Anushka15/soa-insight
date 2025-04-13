package org.nl.utwente.soa.controller;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "org.nl.utwente.soa.insight.models")
@EnableJpaRepositories(basePackages = "org.nl.utwente.soa.controller.repository")
public class SoaInsightApplicationCourses {
    public static void main(String[] args) {
        SpringApplication.run(SoaInsightApplicationCourses.class, args);
    }
}


