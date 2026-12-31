package com.socsentinel.dto.user;

import com.socsentinel.entity.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateUserRequest(
        @Email(message = "Email must be valid")
        @Size(max = 128, message = "Email must not exceed 128 characters")
        String email,

        @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
        String fullName,

        @Size(max = 100, message = "Job title must not exceed 100 characters")
        String jobTitle,

        Boolean active,

        Set<RoleName> roles,

        @Size(min = 8, max = 128, message = "Reset password must be between 8 and 128 characters")
        String newPassword
) {
}
