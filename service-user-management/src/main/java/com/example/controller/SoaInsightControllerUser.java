package com.example.controller;

import com.example.messaging.DeployEventProducer;
import com.example.models.*;
import com.example.models.Module;
import com.example.repository.UserDeployedEnvironmentsRepository;
import com.example.repository.UserRepository;
import com.example.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.threeten.bp.OffsetDateTime;
import org.threeten.bp.ZoneOffset;

import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class SoaInsightControllerUser {

    private final RestTemplate restTemplate = new RestTemplate();

    private final UserRepository userRepository;
    private final UserDeployedEnvironmentsRepository userDeployedEnvironmentsRepository;
    private final DeployEventProducer deployEventProducer;


    @Autowired
    public SoaInsightControllerUser(UserRepository userRepository, UserDeployedEnvironmentsRepository userDeployedEnvironmentsRepository, DeployEventProducer deployEventProducer) {
        this.userRepository = userRepository;
        this.userDeployedEnvironmentsRepository = userDeployedEnvironmentsRepository;
        this.deployEventProducer = deployEventProducer;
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

    @PostMapping("/associate-deployed-environment")
    public ResponseEntity<String> associateDeployedEnvironment(@RequestBody AssociateDeployedEnvironmentRequest associateDeployedEnvironmentRequest) {

        Module module = restTemplate.getForObject("http://nginx/api/service-modules/" + associateDeployedEnvironmentRequest.getModuleId(), Module.class);
        if (module == null) {
            return new ResponseEntity<>("Module not found", HttpStatus.NOT_FOUND);
        }
        String token = associateDeployedEnvironmentRequest.getToken();
        if (token == null || !token.startsWith("Bearer ")) {
            return new ResponseEntity<>("Invalid token", HttpStatus.UNAUTHORIZED);
        }
        token = token.substring(7);



        UUID userId = UUID.fromString(JwtUtil.extractUserId(token));
        User user = userRepository.findUserById(userId).orElse(null);
        if (user != null) {
            UserDeployedEnvironment userDeployedEnvironment = new UserDeployedEnvironment();
            userDeployedEnvironment.setUserId(userId);

            userDeployedEnvironmentsRepository.save(userDeployedEnvironment);

            deployEventProducer.publishDeployCreatedEvent(module.getEnvironmentId(), userDeployedEnvironment);

            return new ResponseEntity<>("Started deployment environment associated to user", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping("/associate-deployed-environment")
    public ResponseEntity<String> associateDeployedEnvironment(@RequestBody UserDeployedEnvironment userDeployedEnvironment) {
        // just update with userDeployedEnvironmentRepository
        UserDeployedEnvironment existingUserDeployedEnvironment = userDeployedEnvironmentsRepository.findById(userDeployedEnvironment.getId()).orElse(null);
        if (existingUserDeployedEnvironment != null) {
            existingUserDeployedEnvironment.setUserId(userDeployedEnvironment.getUserId());
            existingUserDeployedEnvironment.setDeployedIp(userDeployedEnvironment.getDeployedIp());
            existingUserDeployedEnvironment.setDeployedPort(userDeployedEnvironment.getDeployedPort());
            userDeployedEnvironmentsRepository.save(existingUserDeployedEnvironment);
            return new ResponseEntity<>("Updated deployed environment associated to user", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("User deployed environment not found", HttpStatus.NOT_FOUND);
        }

    }

    @GetMapping("/running-instances")
    public ResponseEntity<List<UserDeployedEnvironment>> getRunningInstances(@RequestHeader("Authorization") String authHeader) {
        System.out.println("Received auth header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("Invalid auth header format");
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);
        System.out.println("Extracted token: " + token);

        try {
            System.out.println("Attempting to extract userId from token with JWT parsing");
            String[] chunks = token.split("\\.");
            System.out.println("Token header: " + new String(Base64.getDecoder().decode(chunks[0])));
            System.out.println("Token payload: " + new String(Base64.getDecoder().decode(chunks[1])));

            String userId = JwtUtil.extractUserId(token);
            System.out.println("Successfully extracted userId: " + userId);

            UUID userUUID = UUID.fromString(userId);
            List<UserDeployedEnvironment> runningInstances = userDeployedEnvironmentsRepository.findByUserId(userUUID);
            System.out.println("Found " + runningInstances.size() + " instances for user " + userUUID);

            if (runningInstances.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(runningInstances, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println("Error processing token: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

}
