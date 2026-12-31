package com.socsentinel.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.socsentinel.entity.AuditLog;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.AuditResult;
import com.socsentinel.repository.AuditLogRepository;
import com.socsentinel.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogServiceImpl.class);

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void record(User actor,
                       String actorUsername,
                       String action,
                       String targetResource,
                       String targetId,
                       AuditResult result,
                       String ipAddress,
                       Map<String, Object> metadata) {
        AuditLog entry = new AuditLog();
        entry.setActor(actor);
        entry.setActorUsername((actorUsername == null || actorUsername.isBlank()) ? "system" : actorUsername);
        entry.setAction(action);
        entry.setTargetResource(targetResource);
        entry.setTargetId(targetId);
        entry.setResult(result);
        entry.setIpAddress(ipAddress);

        if (metadata != null && !metadata.isEmpty()) {
            try {
                entry.setMetadataJson(objectMapper.writeValueAsString(metadata));
            } catch (JsonProcessingException ex) {
                log.warn("Failed to serialize audit log metadata for action {}", action);
            }
        }
        auditLogRepository.save(entry);
    }
}
