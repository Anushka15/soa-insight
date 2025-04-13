package org.nl.utwente.soa.insight.security;

import org.nl.utwente.soa.insight.models.User;
import org.nl.utwente.soa.insight.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

        String authHeader = req.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }


        String token = authHeader.substring(7);
        if (!JwtUtil.isTokenValid(token)) {
            chain.doFilter(req, res);
            return;
        }

        System.out.println("Extracted user id : " + JwtUtil.extractUserId(token));
        UUID userId = UUID.fromString(JwtUtil.extractUserId(token));
//        UserDetails user = userRepository.findByUsername(userName)
//                .map(u -> new org.springframework.security.core.userdetails.User(
//                        u.getEmail(), u.getPassword(), List.of())
//                ).orElse(null);

        Optional<User> user = userRepository.findUserById(userId);
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.get().getUserName())
                .password(user.get().getPassword())
                .authorities("ROLE_" + user.get().getRole().name()) // ROLE_ADMIN
                .build();

        if (userDetails != null) {
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(req, res);
    }
}

