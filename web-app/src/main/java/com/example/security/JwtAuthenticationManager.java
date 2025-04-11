package com.example.security;

import com.example.client.AuthClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class JwtAuthenticationManager implements AuthenticationManager {

    private final AuthClient authClient;

    @Autowired
    public JwtAuthenticationManager(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String token = (String) authentication.getCredentials();

        try {
            var response = authClient.validateToken("Bearer " + token);

            // Extract user details from the response
            String username = response.getUsername();
            String role = response.getRole();

            SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);
            return new UsernamePasswordAuthenticationToken(username, token, Collections.singletonList(authority));
        } catch (Exception e) {
            throw new BadCredentialsException("Invalid JWT token", e);
        }
    }
}