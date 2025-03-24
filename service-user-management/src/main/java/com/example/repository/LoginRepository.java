package com.example.repository;

import com.example.models.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginRepository extends JpaRepository<LoginHistory, Long> {

}

