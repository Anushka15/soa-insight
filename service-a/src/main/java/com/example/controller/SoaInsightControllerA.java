package com.example.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/service-a")
class SoaInsightControllerA {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Service A";
    }
    @GetMapping("/fetch-from-b")
    public String fetchFromServiceB() {
        String serviceBUrl = "http://soa-service-b:8082/api/service-b/fetch"; // Change if needed
        return restTemplate.getForObject(serviceBUrl, String.class);
    }
}