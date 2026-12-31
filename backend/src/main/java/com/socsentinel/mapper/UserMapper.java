package com.socsentinel.mapper;

import com.socsentinel.dto.user.UserResponse;
import com.socsentinel.entity.Role;
import com.socsentinel.entity.User;
import com.socsentinel.entity.enums.RoleName;

import java.util.Set;
import java.util.stream.Collectors;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        Set<RoleName> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getJobTitle(),
                user.isActive(),
                roleNames,
                user.getLastLoginAt(),
                user.getLastLoginIp(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
