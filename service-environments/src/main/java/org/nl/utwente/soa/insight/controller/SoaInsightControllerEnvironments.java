package org.nl.utwente.soa.insight.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/service-environments")
class SoaInsightControllerEnvironments {


    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Service Environments";
    }

}