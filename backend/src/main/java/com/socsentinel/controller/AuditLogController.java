package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.audit.AuditLogResponse;
import com.socsentinel.entity.AuditLog;
import com.socsentinel.entity.enums.AuditResult;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-logs")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Audit Logs", description = "Immutable security and platform activity audit trail (SUPER_ADMIN only)")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    public AuditLogController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @Operation(summary = "Query paginated audit logs (SUPER_ADMIN only)")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> listAuditLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetResource,
            @RequestParam(required = false) AuditResult result,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        Specification<AuditLog> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (actor != null && !actor.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("actorUsername")), "%" + actor.trim().toLowerCase() + "%"));
            }
            if (action != null && !action.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("action")), "%" + action.trim().toLowerCase() + "%"));
            }
            if (targetResource != null && !targetResource.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("targetResource")), targetResource.trim().toLowerCase()));
            }
            if (result != null) {
                predicates.add(cb.equal(root.get("result"), result));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Pageable pageable = PageRequest.of(
                Math.max(0, page),
                Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        Page<AuditLogResponse> mapped = auditLogRepository.findAll(spec, pageable).map(SocMappers::toAuditResponse);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(mapped)));
    }
}
