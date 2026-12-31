package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.rule.DetectionRuleResponse;
import com.socsentinel.dto.rule.UpdateDetectionRuleRequest;
import com.socsentinel.entity.enums.Severity;
import com.socsentinel.service.DetectionRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/detection-rules")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Detection Rules", description = "Application-level detection rule catalog (does not alter live Wazuh server rules)")
public class DetectionRuleController {

    private final DetectionRuleService ruleService;

    public DetectionRuleController(DetectionRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    @Operation(summary = "List detection rules catalog with optional filters")
    public ResponseEntity<ApiResponse<List<DetectionRuleResponse>>> listRules(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean enabled) {
        return ResponseEntity.ok(ApiResponse.ok(ruleService.listRules(search, severity, category, enabled)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update application-level rule metadata (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<DetectionRuleResponse>> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDetectionRuleRequest request,
            HttpServletRequest httpRequest) {
        String forwarded = httpRequest.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : httpRequest.getRemoteAddr();
        return ResponseEntity.ok(ApiResponse.ok("Detection rule updated", ruleService.updateRule(id, request, ip)));
    }
}
