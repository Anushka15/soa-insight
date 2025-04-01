package com.example.repository;


import com.example.models.Environment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EnvironmentsRepository extends JpaRepository<Environment, UUID> {
}
