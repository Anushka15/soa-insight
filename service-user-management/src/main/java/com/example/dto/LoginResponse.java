package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String message;

    public LoginResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }
}

