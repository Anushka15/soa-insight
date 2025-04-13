package org.nl.utwente.soa.insight.security;

import org.nl.utwente.soa.insight.models.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.*;

public class JwtUtil {
    private static final String SECRET = "please-help-me-ferygudslgkrehfdiuslgbitresvfn uipgerznzgbrjeskjg;rebgbersgr!!!!!:r;;gre;g;regknrenjkgnresjkbjgreqbhgfkaezrvbgfvezqufvkeuZGVEZIGKHEZ"; // Must match auth service

    public static String extractUserId(String token) {
        try {
            Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
            System.out.println("Using secret key: " + SECRET);

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            System.out.println("Token claims: " + claims);
            return claims.getSubject();
        } catch (Exception e) {
            System.out.println("Token validation error: " + e.getMessage());
            throw e;
        }
    }

    public static Role extractUserRole(String token) {
        try {
            Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
            System.out.println("Using secret key: " + SECRET);

            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            System.out.println("Token claims: " + claims);
            return Role.valueOf((String) claims.get("role"));
        } catch (Exception e) {
            System.out.println("Token validation error: " + e.getMessage());
            throw e;
        }
    }

    public static boolean isTokenValid(String token) {
        try {
            Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
            System.out.println("Using secret key: " + SECRET);

            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);

            return true;
        } catch (Exception e) {
            System.out.println("Token validation error: " + e.getMessage());
            return false;
        }
    }



    public static String generateToken(UUID userId, Role role) {
        Key key = Keys.hmacShaKeyFor(SECRET.getBytes());
//        HashMap<String, Object> claims = new HashMap<>();
//        claims.put("role", role);
        return Jwts.builder()
                .setSubject(userId.toString())
                .claim("role", role)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 hours
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}