package com.socsentinel.dto.user;

import com.socsentinel.entity.enums.RoleName;

import java.time.Instant;
import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String jobTitle,
        boolean active,
        Set<RoleName> roles,
        Instant lastLoginAt,
        String lastLoginIp,
        Instant createdAt,
        Instant updatedAt
) {
}
