package com.example.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenValidationResponse {
    private String username;
    private String role;
    private boolean isValid;
    private Map<String, Object> claims;
}