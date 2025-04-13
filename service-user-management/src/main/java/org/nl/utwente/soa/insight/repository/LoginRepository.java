package org.nl.utwente.soa.insight.repository;

import org.nl.utwente.soa.insight.models.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginRepository extends JpaRepository<LoginHistory, Long> {

}

