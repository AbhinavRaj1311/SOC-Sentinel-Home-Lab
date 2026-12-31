package com.socsentinel.repository;

import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.entity.enums.AlertStatus;
import com.socsentinel.entity.enums.Severity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface SecurityAlertRepository extends JpaRepository<SecurityAlert, Long>, JpaSpecificationExecutor<SecurityAlert> {
    Optional<SecurityAlert> findBySourceEventId(String sourceEventId);
    boolean existsBySourceEventId(String sourceEventId);
    long countBySeverity(Severity severity);
    long countByStatus(AlertStatus status);
    long countByEndpointId(Long endpointId);
}
