package com.example.controller;

import com.example.dto.LoginResponse;
import com.example.dto.LoginUser;
import com.example.dto.RegisterUser;
import com.example.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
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
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginUser request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
