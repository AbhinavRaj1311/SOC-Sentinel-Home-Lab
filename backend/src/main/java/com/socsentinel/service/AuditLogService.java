package com.socsentinel.service;

import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.AuditResult;

import java.util.Map;

public interface AuditLogService {

    void record(User actor,
                String actorUsername,
                String action,
                String targetResource,
                String targetId,
                AuditResult result,
                String ipAddress,
                Map<String, Object> metadata);
}
