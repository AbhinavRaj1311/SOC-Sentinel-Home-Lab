package com.socsentinel.repository;

import com.socsentinel.entity.Endpoint;
import com.socsentinel.entity.enums.EndpointStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface EndpointRepository extends JpaRepository<Endpoint, Long>, JpaSpecificationExecutor<Endpoint> {
    Optional<Endpoint> findByAgentId(String agentId);
    long countByStatus(EndpointStatus status);
}
