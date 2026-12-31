package com.socsentinel.repository;

import com.socsentinel.entity.Incident;
import com.socsentinel.entity.enums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long>, JpaSpecificationExecutor<Incident> {
    Optional<Incident> findByIncidentNumber(String incidentNumber);
    boolean existsByIncidentNumber(String incidentNumber);
    long countByStatus(IncidentStatus status);
}
