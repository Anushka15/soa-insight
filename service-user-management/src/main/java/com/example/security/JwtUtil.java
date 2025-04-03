package com.example.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final RefreshSecret refreshSecret;

//    @Autowired
//    public JwtUtil(RefreshSecret refreshSecret) {
//        this.refreshSecret = refreshSecret;
//    }

    private Key SECRET_KEY;
    private final long EXPIRATION_MS = 86400000; // 1 day

    @PostConstruct
    public void init() {
        this.SECRET_KEY = Keys.hmacShaKeyFor(Base64.getDecoder().decode(refreshSecret.getSecret()));
    }

    public Key generateSecretKey(){
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(refreshSecret.getSecret()));
    }

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody().getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


}

