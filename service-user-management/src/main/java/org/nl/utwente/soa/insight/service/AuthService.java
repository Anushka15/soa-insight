package org.nl.utwente.soa.insight.service;

import org.nl.utwente.soa.insight.dto.LoginResponse;
import org.nl.utwente.soa.insight.dto.LoginUser;
import org.nl.utwente.soa.insight.dto.RegisterUser;
import org.nl.utwente.soa.insight.security.JwtUtil;
import org.nl.utwente.soa.insight.models.LoginHistory;
import org.nl.utwente.soa.insight.models.Role;
import org.nl.utwente.soa.insight.models.User;
import org.nl.utwente.soa.insight.repository.LoginRepository;
import org.nl.utwente.soa.insight.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginRepository loginRepository;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, LoginRepository loginRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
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
            token = JwtUtil.generateToken(userOpt.get().getId(), userOpt.get().getRole());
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

