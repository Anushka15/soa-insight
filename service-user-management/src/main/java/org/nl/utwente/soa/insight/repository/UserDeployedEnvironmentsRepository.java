package org.nl.utwente.soa.insight.repository;

import org.nl.utwente.soa.insight.models.UserDeployedEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserDeployedEnvironmentsRepository extends JpaRepository<UserDeployedEnvironment, Long> {

    List<UserDeployedEnvironment> findByUserId(UUID userId);
}

