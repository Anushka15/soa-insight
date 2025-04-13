package org.nl.utwente.soa.insight.security;

import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;

@Component
public class RefreshSecret {
    private static String currentSecret;
    private static long currentSecretGeneratedAt;
    private static final long ROTATION_INTERVAL_MS = 86400000; // 1 day

    public static synchronized String getCurrentSecret() {
        long now = System.currentTimeMillis();
        if (currentSecret == null || now - currentSecretGeneratedAt >= ROTATION_INTERVAL_MS) {
            currentSecret = generateSecret();
            currentSecretGeneratedAt = now;
        }
        return currentSecret;
    }

    private static String generateSecret() {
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