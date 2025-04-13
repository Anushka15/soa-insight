package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.dto.LoginResponse;
import org.nl.utwente.soa.insight.dto.LoginUser;
import org.nl.utwente.soa.insight.dto.RegisterUser;
import org.nl.utwente.soa.insight.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class SoaInsightControllerAuth {

    private final AuthService authService;

    @Autowired
    public SoaInsightControllerAuth(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Auth service";
    }

    // WORKS
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid RegisterUser request) {
        return ResponseEntity.ok(authService.register(request));
    }

    // WORKS - returns token
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginUser request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(response);
    }
}
