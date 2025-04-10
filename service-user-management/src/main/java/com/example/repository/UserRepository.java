package com.example.repository;

import com.example.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findUserById(UUID user_id);

    boolean existsByUserName(String userName);
    Optional<User> findByUserName(String userName);
}
