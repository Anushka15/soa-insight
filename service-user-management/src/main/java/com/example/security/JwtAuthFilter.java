package com.example.security;

import com.example.models.User;
import com.example.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    @Autowired
    public JwtAuthFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        
        Cookie[] cookies = req.getCookies();
        String token = null;
        
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        if (token == null) {
            chain.doFilter(req, res);
            return;
        }

        if (!JwtUtil.isTokenValid(token)) {
            chain.doFilter(req, res);
            return;
        }

        System.out.println("Extracted user id (from jwt auth filter) : " + JwtUtil.extractUserId(token));
        UUID userId = UUID.fromString(JwtUtil.extractUserId(token));

        Optional<User> user = userRepository.findUserById(userId);

        if (user.isEmpty()) {
            chain.doFilter(req, res);
            return;
        }

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.get().getUserName())
                .password(user.get().getPassword())
                .authorities(user.get().getRole().name())
                .build();

        if (userDetails != null) {
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(req, res);
    }
}

