package org.nl.utwente.soa.insight.repository;


import org.nl.utwente.soa.insight.models.Environment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EnvironmentsRepository extends JpaRepository<Environment, UUID> {
}
