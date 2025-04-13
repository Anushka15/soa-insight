package org.nl.utwente.soa.insight.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/service-b")
class SoaInsightControllerB {

    @GetMapping("/fetch")
    public String fetchData() {
        return "Hello from Service B!";
    }
}