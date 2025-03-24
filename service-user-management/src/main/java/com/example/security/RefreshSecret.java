package com.example.security;

import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;

@Component
public class RefreshSecret {

    private String currentSecret;
    private long currentSecretGeneratedAt;

    private final long ROTATION_INTERVAL_MS = 86400000; // 1 day

    public synchronized String getSecret() {
        long now = System.currentTimeMillis();
        if (currentSecret == null || now - currentSecretGeneratedAt >= ROTATION_INTERVAL_MS) {
            currentSecret = generateSecret();
            currentSecretGeneratedAt = now;
            System.out.println("🔐 New secret generated at: " + Instant.ofEpochMilli(now));
        }
        return currentSecret;
    }

    private String generateSecret() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            keyGen.init(256);
            SecretKey secretKey = keyGen.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate secret", e);
        }
    }
}
