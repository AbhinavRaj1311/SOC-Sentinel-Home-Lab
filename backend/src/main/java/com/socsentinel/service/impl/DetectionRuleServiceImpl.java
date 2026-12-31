package com.socsentinel.service.impl;

import com.socsentinel.dto.rule.DetectionRuleResponse;
import com.socsentinel.dto.rule.UpdateDetectionRuleRequest;
import com.socsentinel.entity.DetectionRule;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.AuditResult;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.DetectionRuleRepository;
import com.socsentinel.security.CurrentUserProvider;
import com.socsentinel.service.AuditLogService;
import com.socsentinel.service.DetectionRuleService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class DetectionRuleServiceImpl implements DetectionRuleService {

    private final DetectionRuleRepository ruleRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuditLogService auditLogService;

    public DetectionRuleServiceImpl(DetectionRuleRepository ruleRepository,
                                    CurrentUserProvider currentUserProvider,
                                    AuditLogService auditLogService) {
        this.ruleRepository = ruleRepository;
        this.currentUserProvider = currentUserProvider;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetectionRuleResponse> listRules(String search, Severity severity, String category, Boolean enabled) {
        String needle = (search != null) ? search.trim().toLowerCase() : "";
        return ruleRepository.findAll(Sort.by(Sort.Direction.ASC, "ruleId")).stream()
                .filter(r -> severity == null || r.getSeverity() == severity)
                .filter(r -> category == null || category.isBlank() || r.getCategory().equalsIgnoreCase(category.trim()))
                .filter(r -> enabled == null || r.isEnabled() == enabled)
                .filter(r -> needle.isEmpty()
                        || r.getRuleId().toLowerCase().contains(needle)
                        || r.getTitle().toLowerCase().contains(needle)
                        || r.getDescription().toLowerCase().contains(needle))
                .map(SocMappers::toRuleResponse)
                .toList();
    }

    @Override
    @Transactional
    public DetectionRuleResponse updateRule(Long id, UpdateDetectionRuleRequest request, String clientIp) {
        DetectionRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Detection rule not found with id: " + id));

        if (request.title() != null && !request.title().isBlank()) {
            rule.setTitle(request.title().trim());
        }
        if (request.description() != null && !request.description().isBlank()) {
            rule.setDescription(request.description().trim());
        }
        if (request.severity() != null) {
            rule.setSeverity(request.severity());
        }
        if (request.enabled() != null) {
            rule.setEnabled(request.enabled());
        }

        rule = ruleRepository.save(rule);

        User actor = currentUserProvider.getCurrentUser();
        auditLogService.record(
                actor,
                actor.getUsername(),
                "DETECTION_RULE_UPDATED",
                "DETECTION_RULE",
                rule.getRuleId(),
                AuditResult.SUCCESS,
                clientIp,
                Map.of("enabled", rule.isEnabled(), "severity", rule.getSeverity().name())
        );
        return SocMappers.toRuleResponse(rule);
    }
}
