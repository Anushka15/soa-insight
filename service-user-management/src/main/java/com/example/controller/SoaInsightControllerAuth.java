package com.example.controller;

import com.example.dto.LoginResponse;
import com.example.dto.LoginUser;
import com.example.dto.RegisterUser;
import com.example.models.TokenValidationResponse;
import com.example.models.User;
import com.example.repository.UserRepository;
import com.example.security.JwtUtil;
import com.example.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-auth")
public class SoaInsightControllerAuth {

    private final AuthService authService;
    private final UserRepository userRepository;

    @Autowired
    public SoaInsightControllerAuth(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    // WORKS
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid RegisterUser request) {
        return ResponseEntity.ok(authService.register(request));
    }

    // WORKS - returns token
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginUser request, HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(request);

        Cookie jwtCookie = new Cookie("jwt", loginResponse.getToken());
        //jwtCookie.setName("jwt", loginResponse.getToken());
        jwtCookie.setHttpOnly(true);  // Prevents JavaScript access
        jwtCookie.setPath("/");       // Available for all paths
        jwtCookie.setMaxAge(3600); // 1 hour

        response.addCookie(jwtCookie);


        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(loginResponse);
    }

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestHeader("Cookie") String cookieHeader) {
        System.out.println("Validating token (header) : " +cookieHeader);
        try {

            String token = null;
            if (cookieHeader != null && cookieHeader.startsWith("jwt=")) {
                token = cookieHeader.substring(4); // Skip "jwt="
            }

            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new TokenValidationResponse(null, null, false, null));
            }
            UUID userId = UUID.fromString(JwtUtil.extractUserId(token));
            Optional<User> user = userRepository.findUserById(userId);
            
            if (user.isPresent() && JwtUtil.isTokenValid(token)) {
                return ResponseEntity.ok(new TokenValidationResponse(
                    user.get().getUserName(),
                    user.get().getRole().name(),
                    true,
                    Map.of(
                        "userId", userId.toString(),
                        "email", user.get().getEmail()
                    )
                ));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new TokenValidationResponse(null, null, false, null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new TokenValidationResponse(null, null, false, null));
        }
    }
}
