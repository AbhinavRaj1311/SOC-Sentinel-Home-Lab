package com.socsentinel.service;

import com.socsentinel.dto.rule.DetectionRuleResponse;
import com.socsentinel.dto.rule.UpdateDetectionRuleRequest;
import com.socsentinel.entity.enums.Severity;

import java.util.List;

public interface DetectionRuleService {

    List<DetectionRuleResponse> listRules(String search, Severity severity, String category, Boolean enabled);

    DetectionRuleResponse updateRule(Long id, UpdateDetectionRuleRequest request, String clientIp);
}
