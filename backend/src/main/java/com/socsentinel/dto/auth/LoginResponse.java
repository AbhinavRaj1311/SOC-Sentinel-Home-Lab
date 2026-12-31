package com.socsentinel.dto.auth;

import com.socsentinel.dto.user.UserResponse;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserResponse user
) {
}
