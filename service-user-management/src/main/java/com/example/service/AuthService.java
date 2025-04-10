package com.example.service;

import com.example.dto.LoginResponse;
import com.example.dto.LoginUser;
import com.example.dto.RegisterUser;
import com.example.models.LoginHistory;
import com.example.models.Role;
import com.example.models.User;
import com.example.repository.LoginRepository;
import com.example.repository.UserRepository;
import com.example.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.threeten.bp.OffsetDateTime;
import org.threeten.bp.ZoneOffset;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginRepository loginRepository;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, LoginRepository loginRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.loginRepository = loginRepository;
    }

    public String register(RegisterUser request) {

        if (userRepository.existsByUserName(request.getUserName())) return "Username taken";

        User user = new User();
        user.setUserName(request.getUserName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(Role.valueOf(request.getRole()));

        userRepository.save(user);
        return "User registered";
    }

    public LoginResponse login(LoginUser request) {
        Optional<User> userOpt = userRepository.findByUserName(request.getUserName());

        boolean success = false;
        String token = null;

        System.out.println("User: " + userOpt);

        System.out.println("Password in request: " + request.getPassword());
        if (userOpt.isPresent()) {
            System.out.println("User found: " + userOpt.get().getUserName());
            System.out.println("Password in DB: " + userOpt.get().getPassword());
        } else {
            System.out.println("User not found");
        }

        if (userOpt.isPresent() &&
                //request.getPassword().equals(userOpt.get().getPassword())) {
                passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            success = true;
            token = jwtUtil.generateToken(userOpt.get().getId());
        }

        System.out.println("Token: " + token);
        System.out.println("Success: " + success);

        // Save login history
        LoginHistory log = new LoginHistory();
        log.setUserName(request.getUserName());
        log.setSuccess(success);
        loginRepository.save(log);

        if (success) {
            return new LoginResponse(token, "Login successful");
        } else {
            throw new BadCredentialsException("Invalid credentials");
        }
    }
}

