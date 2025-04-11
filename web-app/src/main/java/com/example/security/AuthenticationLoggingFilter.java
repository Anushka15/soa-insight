package com.example.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Arrays;

public class AuthenticationLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Cookie[] cookies = request.getCookies();
        String uri = request.getRequestURI();
        String method = request.getMethod();

        // find is there is a cookie jwt or not
        logger.info("Request: {} {} - Auth: {}", method, uri,
                Arrays.stream(cookies).filter(
                        cookie -> "jwt".equals(cookie.getName())
                ).findFirst().map(cookie -> "Present : " + cookie.getValue()).orElse("Not Present"));

        filterChain.doFilter(request, response);

        logger.info("Response: {} {} - Status: {}", method, uri, response.getStatus());
    }
}