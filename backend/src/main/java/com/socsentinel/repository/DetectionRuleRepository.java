package com.socsentinel.repository;

import com.socsentinel.entity.DetectionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface DetectionRuleRepository extends JpaRepository<DetectionRule, Long>, JpaSpecificationExecutor<DetectionRule> {
    Optional<DetectionRule> findByRuleId(String ruleId);
    boolean existsByRuleId(String ruleId);
}
