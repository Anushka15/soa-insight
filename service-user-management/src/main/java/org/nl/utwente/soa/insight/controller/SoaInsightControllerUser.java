package org.nl.utwente.soa.insight.controller;

import org.nl.utwente.soa.insight.messaging.DeployEventProducer;
import org.nl.utwente.soa.insight.security.JwtUtil;
import org.nl.utwente.soa.insight.models.AssociateInstanceRequest;
import org.nl.utwente.soa.insight.models.Module;
import org.nl.utwente.soa.insight.repository.UserDeployedEnvironmentsRepository;
import org.nl.utwente.soa.insight.repository.UserRepository;
import org.nl.utwente.soa.insight.models.User;
import org.nl.utwente.soa.insight.models.UserDeployedEnvironment;
import org.nl.utwente.soa.insight.messaging.DeployEventProducer;
import org.nl.utwente.soa.insight.models.*;
import org.nl.utwente.soa.insight.repository.UserDeployedEnvironmentsRepository;
import org.nl.utwente.soa.insight.repository.UserRepository;
import org.nl.utwente.soa.insight.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/service-users")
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
    // Getting all users
    @GetMapping("/users")
    public List<User> get_all_users() {
        return userRepository.findAll();
    }

    // WORKS
    // Getting a particular user with userId
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable UUID userId, @RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        String token = authHeader.substring(7);
        String extractUserId = JwtUtil.extractUserId(token);
        Role extractedRole = JwtUtil.extractUserRole(token);


        if (extractUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        if (!extractUserId.equals(userId.toString()) && !extractedRole.equals(Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }



        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // If not logged in - gives 403
    // If logged in as a STUDENT - gives 403
    // Works when logged in as ADMIN
    // Updating a user with a given userId
    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable UUID userId, @RequestBody UserUpdateRequest updatedUser, @RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        String token = authHeader.substring(7);
        String extractUserId = JwtUtil.extractUserId(token);
        Role extractedRole = JwtUtil.extractUserRole(token);

        if (extractUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        if (!extractUserId.equals(userId.toString()) && !extractedRole.equals(Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        return userRepository.findById(userId)
                .map(existingUser -> {
                    existingUser.setEmail(updatedUser.getEmail());
                    existingUser.setFirstName(updatedUser.getFirstName());
                    existingUser.setLastName(updatedUser.getLastName());
                    existingUser.setUserName(updatedUser.getUserName());
                    existingUser.setRole(Role.valueOf(updatedUser.getRole()));
                    userRepository.save(existingUser);
                    return ResponseEntity.ok(existingUser);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // If not logged in - gives 403
    // If logged in as a STUDENT - gives 403
    // Works when logged in as ADMIN
    // Deleting a user with a given userId
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId, @RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        String token = authHeader.substring(7);
        String extractUserId = JwtUtil.extractUserId(token);
        Role extractedRole = JwtUtil.extractUserRole(token);

        if (extractUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        if (!extractUserId.equals(userId.toString()) && !extractedRole.equals(Role.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/associate-instance")
    public ResponseEntity<String> associateInstance(@RequestBody AssociateInstanceRequest associateInstanceRequest) {

        Module module = restTemplate.getForObject("http://nginx/api/service-modules/" + associateInstanceRequest.getModuleId(), Module.class);
        if (module == null) {
            return new ResponseEntity<>("Module not found", HttpStatus.NOT_FOUND);
        }
        String token = associateInstanceRequest.getToken();
        if (token == null || !token.startsWith("Bearer ")) {
            return new ResponseEntity<>("Invalid token", HttpStatus.UNAUTHORIZED);
        }
        token = token.substring(7);



        UUID userId = UUID.fromString(JwtUtil.extractUserId(token));
        User user = userRepository.findUserById(userId).orElse(null);
        if (user != null) {
            UserDeployedEnvironment userDeployedEnvironment = new UserDeployedEnvironment();
            userDeployedEnvironment.setUserId(userId);
            userDeployedEnvironment.setDisplayName("Creating instance...");
            userDeployedEnvironment.setEnvironmentId(module.getEnvironmentId());

            userDeployedEnvironmentsRepository.save(userDeployedEnvironment);

            deployEventProducer.publishDeployCreatedEvent(userDeployedEnvironment);

            return new ResponseEntity<>("Started deployment environment associated to user", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/restart-instance/{instanceId}")
    public ResponseEntity<String> restartInstance(@PathVariable Long instanceId, @RequestHeader("Authorization") String authHeader) {
        try {
            System.out.println("Restarting instance with ID: " + instanceId);

            // Validate the token and extract user information
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid authorization header");
            }
            String token = authHeader.substring(7);
            String userId = JwtUtil.extractUserId(token);

            // Perform the restart logic (e.g., update instance status in the database)
            UserDeployedEnvironment instance = userDeployedEnvironmentsRepository.findById(instanceId)
                    .orElseThrow(() -> new IllegalArgumentException("Instance not found"));
            if (!instance.getUserId().toString().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Unauthorized to restart this instance");
            }

            // Simulate restart logic
            //userDeployedEnvironmentsRepository.save(instance);
            deployEventProducer.publishDeployRestartEvent(instance);

            return ResponseEntity.ok("Instance restart asked successfully!");
        } catch (Exception e) {
            System.err.println("Error restarting instance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to restart instance: " + e.getMessage());
        }
    }

    @PostMapping("/terminate-instance/{instanceId}")
    public ResponseEntity<String> terminateInstance(@PathVariable Long instanceId, @RequestHeader("Authorization") String authHeader) {
        try {
            System.out.println("Terminating instance with ID: " + instanceId);

            // Validate the token and extract user information
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid authorization header");
            }
            String token = authHeader.substring(7);
            String userId = JwtUtil.extractUserId(token);

            // Perform the termination logic (e.g., delete instance from the database)
            UserDeployedEnvironment instance = userDeployedEnvironmentsRepository.findById(instanceId)
                    .orElseThrow(() -> new IllegalArgumentException("Instance not found"));
            if (!instance.getUserId().toString().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Unauthorized to terminate this instance");
            }

            // Simulate termination logic
            deployEventProducer.publishDeployTerminateEvent(instance);

            return ResponseEntity.ok("Instance terminatation asked successfully!");
        } catch (Exception e) {
            System.err.println("Error terminating instance: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to terminate instance: " + e.getMessage());
        }
    }

    @PutMapping("/associate-instance")
    public ResponseEntity<String> updateAssociateInstance(@RequestBody UserDeployedEnvironment userDeployedEnvironment) {
        // just update with userDeployedEnvironmentRepository
        UserDeployedEnvironment existingUserDeployedEnvironment = userDeployedEnvironmentsRepository.findById(userDeployedEnvironment.getId()).orElse(null);
        if (existingUserDeployedEnvironment != null) {
            existingUserDeployedEnvironment.setUserId(userDeployedEnvironment.getUserId());
            existingUserDeployedEnvironment.setDeployedIp(userDeployedEnvironment.getDeployedIp());
            existingUserDeployedEnvironment.setDeployedPort(userDeployedEnvironment.getDeployedPort());
            existingUserDeployedEnvironment.setDisplayName(userDeployedEnvironment.getDisplayName());
            existingUserDeployedEnvironment.setEnvironmentId(userDeployedEnvironment.getEnvironmentId());
            userDeployedEnvironmentsRepository.save(existingUserDeployedEnvironment);
            return new ResponseEntity<>("Updated deployed environment associated to user", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("User deployed environment not found", HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/delete-instance/{instanceId}")
    public ResponseEntity<String> deleteInstance(@PathVariable Long instanceId) {
        try {
            userDeployedEnvironmentsRepository.deleteById(instanceId);
            return new ResponseEntity<>("Deleted deployed environment associated to user", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to delete deployed environment", HttpStatus.INTERNAL_SERVER_ERROR);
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
