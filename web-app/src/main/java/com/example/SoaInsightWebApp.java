package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class SoaInsightWebApp {
    public static void main(String[] args) {
        SpringApplication.run(SoaInsightWebApp.class, args);
    }
}


