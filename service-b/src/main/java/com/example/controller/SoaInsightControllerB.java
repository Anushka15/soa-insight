package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/service-b")
class SoaInsightControllerB {

    @GetMapping("/fetch")
    public String fetchData() {
        return "Hello from Service B!";
    }
}