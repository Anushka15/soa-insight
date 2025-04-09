package com.example.controller;

import com.example.models.Role;
import com.example.models.User;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.threeten.bp.OffsetDateTime;
import org.threeten.bp.ZoneOffset;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class SoaInsightControllerUser {

    private final RestTemplate restTemplate = new RestTemplate();

    private final UserRepository userRepository;

    @Autowired
    public SoaInsightControllerUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // WORKS
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from User service";
    }

    // WORKS
    // Getting all users
    @GetMapping("/get-all-users")
    public List<User> get_all_users() {
        return userRepository.findAll();
    }

    // WORKS
    // Getting a particular user with userId
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable UUID userId) {
        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // If not logged in - gives 403
    // If logged in as a STUDENT - gives 403
    // Works when logged in as ADMIN
    // Updating a user with a given userId
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable UUID userId, @RequestBody User updatedUser) {
        return userRepository.findById(userId)
                .map(existingUser -> {
                    existingUser.setEmail(updatedUser.getEmail());
                    existingUser.setFirstName(updatedUser.getFirstName());
                    existingUser.setLastName(updatedUser.getLastName());
                    userRepository.save(existingUser);
                    return ResponseEntity.ok(existingUser);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // If not logged in - gives 403
    // If logged in as a STUDENT - gives 403
    // Works when logged in as ADMIN
    // Deleting a user with a given userId
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) {
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(userId);
        return ResponseEntity.noContent().build();
    }

}
